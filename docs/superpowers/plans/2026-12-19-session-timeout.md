# Session Timeout Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Cerrar la sesión tras 5 minutos en segundo plano y al volver a abrir la app después de cerrarla o quitarla de recientes, conservando biometría y flujos actuales.

**Architecture:** `SessionManager` centraliza las preferencias y la marca `session_last_background_at`. `SimplesNotasApp` registra cuándo la app pasa a segundo plano; `BaseActivity` revisa el timeout al volver a primer plano y redirige a `WelcomeActivity`; `MainActivity` limpia la sesión en un arranque nuevo de la tarea.

**Tech Stack:** Java 11, Android SDK (minSdk 28, compileSdk/targetSdk 36), AppCompat, JUnit 4, sin dependencias nuevas.

**Spec:** `docs/superpowers/specs/2026-12-19-session-timeout-design.md`

## Global Constraints
- Java puro, sin Kotlin ni dependencias nuevas.
- `minSdk 28`; mantener Java 11.
- Timeout exacto: `5 * 60 * 1000L` ms.
- No borrar `biometric_enabled` ni `biometric_user_id` al expirar o cerrar sesión.
- No usar servicios, alarmas ni temporizadores en segundo plano.

## Review Focus
- Volver antes de 5 min y luego seguir en primer plano más de 5 min: no debe expirar por la marca vieja; la marca se limpia al volver (Task 1, test `foregroundBeforeTimeoutKeepsUserAndClearsMarker`).
- Expirar mientras se está en `NotesListActivity` o `NoteEditActivity` y volver a la app: debe redirigir a `WelcomeActivity` y limpiar la pila (Task 2, verificación manual).
- Reabrir desde el launcher tras quitar la app de recientes antes de 5 min: debe limpiar la sesión (Task 2, verificación manual).
- Biometría configurada no debe perderse al expirar ni al cerrar sesión (Task 1, test `foregroundAtTimeoutClearsSessionButKeepsBiometrics`; logout en Task 3).
- Navegar entre actividades de la app no debe contar como segundo plano ni reiniciar el contador (Task 2, contador de `SimplesNotasApp` y verificación manual).

---

### Task 1: SessionManager y lógica de expiración

**Files:**
- Create: `app/src/main/java/com/rodrigoangeloni/simplesnotas/SessionManager.java`
- Test: `app/src/test/java/com/rodrigoangeloni/simplesnotas/SessionManagerTest.java`

**Interfaces:**
- Consumes: nada.
- Produces:
  - `public final class SessionManager` con constantes públicas `PREFS_NAME = "SimplesNotasPrefs"`, `KEY_USER_ID = "logged_in_user_id"`, `KEY_BIOMETRIC_ENABLED = "biometric_enabled"`, `KEY_BIOMETRIC_USER_ID = "biometric_user_id"`, `KEY_LAST_BACKGROUND_AT = "session_last_background_at"`, `SESSION_TIMEOUT_MS = 5 * 60 * 1000L`.
  - `public static int getLoggedInUserId(Context context)`
  - `public static void setLoggedInUserId(Context context, int userId)`
  - `public static void clearSession(Context context)`
  - `public static void onAppBackgrounded(Context context)`
  - `public static boolean checkTimeoutOnForeground(Context context)`
  - Sobrecargas package-private para pruebas: `static int getLoggedInUserId(SharedPreferences prefs)`, `static void setLoggedInUserId(SharedPreferences prefs, int userId)`, `static void clearSession(SharedPreferences prefs)`, `static void onAppBackgrounded(SharedPreferences prefs, long nowMillis)`, `static boolean checkTimeoutOnForeground(SharedPreferences prefs, long nowMillis)`, `static boolean isExpired(long nowMillis, long backgroundAtMillis, long timeoutMillis)`.

- [ ] **Step 1: Write the failing test**

Create `SessionManagerTest.java` with an `InMemoryPrefs` test helper (implementación de `SharedPreferences` respaldada por un `HashMap`, suficiente para `getInt`/`getLong`/`getBoolean`/`contains`/`edit`/`put*`/`remove`/`apply`) and these tests:

```java
package com.rodrigoangeloni.simplesnotas;

import android.content.SharedPreferences;
import org.junit.Test;
import static org.junit.Assert.*;

public class SessionManagerTest {
    private static final long TIMEOUT = 5 * 60 * 1000L;

    @Test public void notExpiredBeforeTimeout() {
        assertFalse(SessionManager.isExpired(1_000_000L + TIMEOUT - 1, 1_000_000L, TIMEOUT));
    }

    @Test public void expiredAtTimeout() {
        assertTrue(SessionManager.isExpired(1_000_000L + TIMEOUT, 1_000_000L, TIMEOUT));
    }

    @Test public void notExpiredWithoutBackgroundTimestamp() {
        assertFalse(SessionManager.isExpired(1_000_000L, 0L, TIMEOUT));
    }

    @Test public void notExpiredIfClockMovedBackwards() {
        assertFalse(SessionManager.isExpired(999_000L, 1_000_000L, TIMEOUT));
    }

    @Test public void backgroundWithoutSessionDoesNotWriteMarker() {
        SharedPreferences prefs = new InMemoryPrefs();
        SessionManager.onAppBackgrounded(prefs, 5_000L);
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
    }

    @Test public void foregroundBeforeTimeoutKeepsUserAndClearsMarker() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putInt(SessionManager.KEY_USER_ID, 7)
                .putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L).apply();
        assertFalse(SessionManager.checkTimeoutOnForeground(prefs, 1_000L + TIMEOUT - 1));
        assertEquals(7, SessionManager.getLoggedInUserId(prefs));
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
    }

    @Test public void foregroundAtTimeoutClearsSessionButKeepsBiometrics() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putInt(SessionManager.KEY_USER_ID, 7)
                .putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L)
                .putBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, true)
                .putInt(SessionManager.KEY_BIOMETRIC_USER_ID, 7).apply();
        assertTrue(SessionManager.checkTimeoutOnForeground(prefs, 1_000L + TIMEOUT));
        assertFalse(prefs.contains(SessionManager.KEY_USER_ID));
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
        assertTrue(prefs.getBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, false));
        assertEquals(7, prefs.getInt(SessionManager.KEY_BIOMETRIC_USER_ID, -1));
    }

    @Test public void setLoggedInUserIdClearsStaleBackgroundMarker() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L).apply();
        SessionManager.setLoggedInUserId(prefs, 9);
        assertEquals(9, SessionManager.getLoggedInUserId(prefs));
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
    }

    @Test public void foregroundWithoutUserReturnsFalse() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L).apply();
        assertFalse(SessionManager.checkTimeoutOnForeground(prefs, 1_000_000L));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.rodrigoangeloni.simplesnotas.SessionManagerTest"`
Expected: FAIL de compilación porque `SessionManager` no existe.

- [ ] **Step 3: Implement `SessionManager` in `SessionManager.java`**

Implementa la clase final con constructor privado, `prefs(Context)` usando `context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)`, y las sobrecargas públicas/package-private indicadas con este comportamiento:
- `getLoggedInUserId(prefs)` devuelve `prefs.getInt(KEY_USER_ID, -1)`.
- `setLoggedInUserId(prefs, userId)` guarda `KEY_USER_ID` y elimina `KEY_LAST_BACKGROUND_AT` con `edit().apply()`.
- `clearSession(prefs)` elimina `KEY_USER_ID` y `KEY_LAST_BACKGROUND_AT`; no toca las claves de biometría.
- `onAppBackgrounded(prefs, nowMillis)` solo guarda `KEY_LAST_BACKGROUND_AT = nowMillis` si `getLoggedInUserId(prefs) != -1`.
- `checkTimeoutOnForeground(prefs, nowMillis)`: si no hay usuario o la marca es `<= 0`, devuelve `false`; si `isExpired(nowMillis, marca, SESSION_TIMEOUT_MS)` llama a `clearSession(prefs)` y devuelve `true`; si no, elimina `KEY_LAST_BACKGROUND_AT` con `apply()` y devuelve `false`.
- `isExpired(nowMillis, backgroundAtMillis, timeoutMillis)` devuelve `backgroundAtMillis > 0L && nowMillis - backgroundAtMillis >= timeoutMillis`.
- Los métodos públicos con `Context` delegan en las sobrecargas usando `prefs(context)` y `System.currentTimeMillis()`.

- [ ] **Step 4: Run test to verify it passes**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.rodrigoangeloni.simplesnotas.SessionManagerTest"`
Expected: PASS, 9 tests.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/rodrigoangeloni/simplesnotas/SessionManager.java app/src/test/java/com/rodrigoangeloni/simplesnotas/SessionManagerTest.java
git commit -m "feat: add session timeout manager"
```

---

### Task 2: Ciclo de vida de la app, BaseActivity y limpieza al arrancar

**Files:**
- Create: `app/src/main/java/com/rodrigoangeloni/simplesnotas/SimplesNotasApp.java`
- Create: `app/src/main/java/com/rodrigoangeloni/simplesnotas/BaseActivity.java`
- Modify: `app/src/main/AndroidManifest.xml`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/MainActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/WelcomeActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/RegisterActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/LoginActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/NotesListActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/NoteEditActivity.java`

**Interfaces:**
- Consumes: `SessionManager.clearSession(Context)`, `SessionManager.getLoggedInUserId(Context)`, `SessionManager.onAppBackgrounded(Context)`, `SessionManager.checkTimeoutOnForeground(Context)` de Task 1.
- Produces: `SimplesNotasApp` registrada como `Application`; `BaseActivity` base de las 5 actividades de UI.

- [ ] **Step 1: Implement `SimplesNotasApp`**

`public class SimplesNotasApp extends Application implements Application.ActivityLifecycleCallbacks`, con contador `int startedActivities = 0`; en `onCreate` llama `registerActivityLifecycleCallbacks(this)`; en `onActivityStarted` incrementa; en `onActivityStopped` decrementa y si queda en `0` llama `SessionManager.onAppBackgrounded(this)`. Los demás callbacks de la interfaz quedan vacíos.

- [ ] **Step 2: Implement `BaseActivity`**

`public abstract class BaseActivity extends AppCompatActivity`: en `onStart()` llama `super.onStart()` y luego, si `SessionManager.checkTimeoutOnForeground(this)`, crea `Intent(this, WelcomeActivity.class)`, agrega `Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK`, llama `startActivity(intent)` y `finish()`.

- [ ] **Step 3: Wire manifest and activities**

- En `AndroidManifest.xml`, agrega `android:name=".SimplesNotasApp"` al tag `<application>`.
- `WelcomeActivity`, `RegisterActivity`, `LoginActivity`, `NotesListActivity` y `NoteEditActivity` pasan de `extends AppCompatActivity` a `extends BaseActivity`; elimina sus imports de `androidx.appcompat.app.AppCompatActivity`.
- En `MainActivity`, elimina `PREFS_NAME`, `KEY_USER_ID` y el uso de `SharedPreferences`; en `onCreate`, antes de enrutar, ejecuta `if (savedInstanceState == null) { SessionManager.clearSession(this); }`, luego `int userId = SessionManager.getLoggedInUserId(this)` y mantiene el enrutamiento actual a `NotesListActivity` o `WelcomeActivity` con `finish()`.

- [ ] **Step 4: Build and run unit tests**

Run: `.\gradlew.bat assembleDebug testDebugUnitTest`
Expected: BUILD SUCCESSFUL, todos los tests existentes pasan.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/AndroidManifest.xml app/src/main/java/com/rodrigoangeloni/simplesnotas/SimplesNotasApp.java app/src/main/java/com/rodrigoangeloni/simplesnotas/BaseActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/MainActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/WelcomeActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/RegisterActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/LoginActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/NotesListActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/NoteEditActivity.java
git commit -m "feat: expire session on background timeout and fresh launch"
```

---

### Task 3: Centralizar preferencias en las actividades y documentar

**Files:**
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/LoginActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/RegisterActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/NotesListActivity.java`
- Modify: `app/src/main/java/com/rodrigoangeloni/simplesnotas/NoteEditActivity.java`
- Modify: `AGENTS.md`

**Interfaces:**
- Consumes: constantes y métodos públicos de `SessionManager` de Task 1.
- Produces: ninguna interfaz nueva; las actividades usan `SessionManager` como única fuente de preferencias.

- [ ] **Step 1: Update LoginActivity and RegisterActivity**

- Elimina las constantes privadas `PREFS_NAME`, `KEY_USER_ID`, `KEY_BIOMETRIC_ENABLED` y `KEY_BIOMETRIC_USER_ID` de ambas clases.
- Reemplaza las referencias a las preferencias por `SessionManager.PREFS_NAME`, `SessionManager.KEY_BIOMETRIC_ENABLED` y `SessionManager.KEY_BIOMETRIC_USER_ID` según corresponda.
- Al guardar el usuario tras login/registro exitoso o tras login biométrico, usa `SessionManager.setLoggedInUserId(this, userId)` en lugar de editar `logged_in_user_id` directamente.
- Mantén la escritura de `biometric_enabled` y `biometric_user_id` en el diálogo de habilitación biométrica igual que hoy.

- [ ] **Step 2: Update NotesListActivity and NoteEditActivity**

- Elimina las constantes privadas `PREFS_NAME` y `KEY_USER_ID` de ambas clases.
- En `NotesListActivity`, obtén el usuario con `SessionManager.getLoggedInUserId(this)` y, en el botón de cerrar sesión, llama a `SessionManager.clearSession(this)` antes de ir a `WelcomeActivity` (elimina la variable `prefs` local si queda sin uso).
- En `NoteEditActivity`, obtén el usuario con `SessionManager.getLoggedInUserId(this)` y elimina la variable `prefs` local y el import de `SharedPreferences`.

- [ ] **Step 3: Update AGENTS.md**

Actualiza la viñeta de sesión de `AGENTS.md`: las claves de `SimplesNotasPrefs` ahora viven en `SessionManager`; la sesión expira tras 5 min en segundo plano (`BaseActivity` + `SimplesNotasApp`) y se limpia en un arranque nuevo desde el launcher (`MainActivity`); `clearSession` conserva la biometría. Mantén el archivo compacto.

- [ ] **Step 4: Build and run all tests**

Run: `.\gradlew.bat assembleDebug testDebugUnitTest`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/rodrigoangeloni/simplesnotas/LoginActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/RegisterActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/NotesListActivity.java app/src/main/java/com/rodrigoangeloni/simplesnotas/NoteEditActivity.java AGENTS.md
git commit -m "refactor: centralize session preferences in SessionManager"
```

---

## Verificación manual (dispositivo o emulador)

- [ ] Iniciar sesión, ir a Inicio, esperar más de 5 minutos y volver por recientes: debe abrir `WelcomeActivity`.
- [ ] Iniciar sesión, ir a Inicio y volver antes de 5 minutos: debe seguir en la lista de notas.
- [ ] Tras volver antes de 5 minutos, permanecer en la app más de 5 minutos y navegar entre notas: la sesión debe mantenerse.
- [ ] Iniciar sesión, quitar la app de recientes y reabrirla: debe mostrar `WelcomeActivity`.
- [ ] Con biometría habilitada, dejar expirar la sesión y entrar a Login: debe pedir huella/rostro y permitir entrar.
- [ ] Cerrar sesión desde el botón: debe volver a `WelcomeActivity` y la biometría debe seguir habilitada.
