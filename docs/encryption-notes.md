# Cifrado de notas (AES/GCM + Android Keystore)

## Cambio
Las notas (título y contenido) se guardan **cifradas** en `SimplesNotas.db`.
- Algoritmo: **AES/GCM (256 bits)** con tag de 128 bits.
- Clave: generada y guardada en **Android Keystore** (alias `simples_notas_notes_key`), no en la base de datos.
- Generación de clave: `KeyGenParameterSpec` con propósitos `ENCRYPT`/`DECRYPT`, modo `GCM`, sin padding y tamaño 256. La clave la crea el `KeyGenerator` del Keystore (no se usa `setEntry`).
- IV: de 12 bytes, generado por el propio `Cipher` en cada cifrado.
- Formato en disco: `enc:v1:` + `Base64(IV de 12 bytes + ciphertext + tag)`.
- Si el cifrado falla, la nota **no se guarda** (`insertNota`/`updateNota` devuelven `false`); nunca se cae silenciosamente a texto plano.

## Compatibilidad
- Las notas viejas en texto plano no tienen el prefijo `enc:v1:` y se leen tal cual.
- El prefijo evita intentar descifrar texto plano que casualmente sea Base64 válido.
- No cambia la UI ni el flujo de login / biometría / timeout (5 min).

## Seguridad
- El respaldo de Google Drive guarda las notas **cifradas**: sin la clave del celular (Android Keystore, no exportable) nadie puede leerlas.
- Si roban el celular, la base de datos no revela el contenido.
- Si la clave se pierde o se invalida, `decryptText` registra el error y devuelve el valor almacenado (no se pierde el dato, pero deja de ser legible).

## Verificación
- Compilación: `gradlew clean assembleRelease testDebugUnitTest` (13/13 tests) y verificación de firma con `apksigner`.
- Pruebas instrumentadas en un dispositivo real (Android 12) con el APK release instalado: `NotesEncryptionInstrumentedTest` → OK (2/2):
  - Una nota nueva se guarda con prefijo `enc:v1:` y sin el texto plano, y se lee descifrada (alta, lectura y edición).
  - Una nota vieja en texto plano se sigue leyendo tal cual.
- Archivos modificados: `app/src/main/java/com/rodrigoangeloni/simplesnotas/DatabaseHelper.java`
  - `insertNota` / `updateNota` cifran antes de guardar y fallan si el cifrado falla.
  - `getNotasByUsuario` / `getNotaById` descifran al leer.
- Prueba instrumentada: `app/src/androidTest/java/com/rodrigoangeloni/simplesnotas/NotesEncryptionInstrumentedTest.java`.

## Prueba en teléfono real
1. Instalar el APK y crear una nota nueva.
2. Abrir la app: debe mostrar el título y contenido descifrados.
3. Cerrar la app y abrirla de nuevo: la nota sigue visible.
4. Verificar en la base de datos (`adb shell` / inspeccionar `SimplesNotas.db`) que `titulo` y `contenido` empiezan con `enc:v1:` y están en Base64, no en texto plano.
