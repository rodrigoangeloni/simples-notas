# Timeout de sesión — diseño

Fecha: 2026-12-19

## Intención y por qué
Hoy `MainActivity` lee `logged_in_user_id` de `SimplesNotasPrefs` y entra directo a `NotesListActivity`; solo el botón de cerrar sesión borra ese valor. Por eso la sesión nunca expira al cerrar la app ni al dejarla en segundo plano.

Se quiere que la sesión se cierre tras 5 minutos en segundo plano y que se limpie al volver a abrir la app después de cerrarla o quitarla de recientes.

## Objetivos
- Expirar la sesión tras 5 minutos en segundo plano.
- Limpiar la sesión cuando la app se abre de nuevo después de cerrarse o quitarse de recientes.
- Mantener la sesión si se vuelve a la app antes de los 5 minutos y la tarea sigue viva.
- Conservar la preferencia de biometría y el flujo actual de login biométrico.
- Centralizar las claves de `SimplesNotasPrefs` que hoy están duplicadas en varias actividades.

## No objetivos
- Cambiar contraseñas, esquema de base de datos o pantallas de la app.
- Agregar una pantalla de ajustes para configurar el tiempo.
- Usar servicios en segundo plano, alarmas o temporizadores que cierren la sesión activamente.
- Borrar la inscripción biométrica al expirar o cerrar sesión.

## Restricciones
- Java puro, sin dependencias nuevas, `minSdk 28`.
- Las actividades actuales extienden `AppCompatActivity`.
- `MainActivity` es el router del launcher y llama `finish()` al arrancar.

## Enfoques considerados
1. **Marca de tiempo persistida + control en el ciclo de vida (elegido).** `Application` registra cuándo la app pasa a segundo plano y una `BaseActivity` revisa el tiempo al volver a primer plano. Sobrevive a que Android mate el proceso y no requiere dependencias.
2. **Sesión solo en memoria (descartado).** Más simple, pero pierde la sesión si Android mata el proceso en segundo plano aunque el usuario vuelva antes del timeout, y obliga a cambiar cómo todas las pantallas leen el usuario.
3. **Servicio o `AlarmManager` que cierre la sesión en segundo plano (descartado).** Android restringe la ejecución en segundo plano, requeriría notificaciones/servicio en primer plano y sería poco fiable si el proceso muere.

## Diseño
- **`SessionManager`** (nueva utilidad en `com.rodrigoangeloni.simplesnotas`):
  - Única fuente de las claves de `SimplesNotasPrefs` de sesión y biometría; se actualizan las actividades que hoy las duplican.
  - Constante `SESSION_TIMEOUT_MS = 5 * 60 * 1000L`.
  - Clave nueva `session_last_background_at` (long, `System.currentTimeMillis()`).
  - `setLoggedInUserId(...)` guarda el usuario y borra la marca de segundo plano.
  - `clearSession(...)` borra `logged_in_user_id` y `session_last_background_at`, sin tocar las claves de biometría.
  - `onAppBackgrounded(...)` guarda la hora actual solo si hay un usuario logueado.
  - `checkTimeoutOnForeground(...)`: si hay usuario y marca de segundo plano, expira si `ahora - marca >= 5 min` (borra la sesión y devuelve `true`); si no expiró, limpia la marca para que el tiempo en primer plano no cuente; sin usuario no hace nada.
  - Predicado puro `isExpired(now, backgroundAt, timeout)` para poder probarlo con JUnit.
- **`SimplesNotasApp extends Application`** (registrada en `AndroidManifest.xml`):
  - Implementa `ActivityLifecycleCallbacks` y cuenta actividades iniciadas/detenidas.
  - Cuando el contador llega a 0 (app a segundo plano), llama `SessionManager.onAppBackgrounded(...)`.
- **`BaseActivity extends AppCompatActivity`**:
  - La extienden `WelcomeActivity`, `RegisterActivity`, `LoginActivity`, `NotesListActivity` y `NoteEditActivity`.
  - En `onStart`, llama `SessionManager.checkTimeoutOnForeground(...)`; si expiró, abre `WelcomeActivity` con `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` y llama `finish()`.
- **`MainActivity`**:
  - Si `savedInstanceState == null` (arranque nuevo de la tarea, p. ej. tras quitarla de recientes o cerrar la app), llama `SessionManager.clearSession(...)` antes de decidir a qué pantalla ir.
  - Si la tarea existente vuelve a primer plano, `MainActivity` no se recrea; el control lo hace `BaseActivity`.
- **Flujos existentes**:
  - `LoginActivity` y `RegisterActivity` guardan el usuario con `SessionManager.setLoggedInUserId(...)`.
  - El botón de cerrar sesión de `NotesListActivity` usa `SessionManager.clearSession(...)`; la biometría se conserva igual que hoy.
  - Los guards `userId == -1` de `NotesListActivity` y `NoteEditActivity` se mantienen como defensa adicional.

## Verificación
- Test unitario JUnit para `SessionManager.isExpired` (antes del límite, en el límite, sin marca de segundo plano, reloj hacia atrás).
- Comprobación manual: volver antes de 5 min mantiene la sesión; volver después de 5 min lleva a `WelcomeActivity`; quitar de recientes y reabrir lleva a `WelcomeActivity`; el login biométrico sigue funcionando; cerrar sesión sigue funcionando.
- `./gradlew assembleDebug testDebugUnitTest`.
