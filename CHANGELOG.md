# Changelog

Todos los cambios notables de este proyecto se documentan en este archivo.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [2.6] - 2026-12-27

### Changed
- Mensaje de bienvenida refinado: “Guardá tus notas, contraseñas, PIN o cualquier texto importante con cifrado de máxima seguridad. Thony, el gato persa, los cuidará por ti.”
- Versión actualizada a `2.6` (`versionCode 8`).

## [2.5] - 2026-12-27

### Added
- Enlace “Ver nuevas versiones en GitHub” en la pantalla de bienvenida para consultar la última release.
- Nuevo mensaje de bienvenida con Thony como guardián: “Guarda tus notas, contraseñas y PIN. Thony, tu gato persa, los cuidará por ti.”

### Changed
- “Iniciar Sesión” ahora aparece arriba de “Registrarse” en la pantalla de bienvenida.
- Versión actualizada a `2.5` (`versionCode 7`).

## [2.4] - 2026-12-27

### Added
- Crédito “Desarrollado por Rodrigo Angeloni” en la parte inferior de la pantalla de bienvenida.

### Changed
- Versión actualizada a `2.4` (`versionCode 6`).

## [2.3] - 2026-12-27

### Added
- Cifrado de notas (título y contenido) con AES/GCM de 256 bits y clave guardada en Android Keystore.
- Prueba instrumentada `NotesEncryptionInstrumentedTest` para verificar el cifrado en un dispositivo real.

### Changed
- Versión actualizada a `2.3` (`versionCode 5`).
- Documentación de seguridad actualizada para reflejar el cifrado de notas.

### Security
- Las notas nuevas se guardan cifradas en `SimplesNotas.db` y en los respaldos, no en texto plano.
- Si el cifrado falla, la nota no se guarda (sin fallback silencioso a texto plano).
- Las notas existentes en texto plano se siguen leyendo sin migración manual.

## [2.2] - 2026-12-19

### Added
- Firma de release estable con un keystore propio configurado mediante `keystore.properties` (fuera de Git).
- Guía de firma en `docs/releases/signing.md`.

### Changed
- Versión actualizada a `2.2` (`versionCode 4`).
- El APK publicado pasa a ser un build `release` firmado con el keystore de release en lugar del APK de depuración.

### Fixed
- Se establece una firma consistente para futuras actualizaciones sin conflictos de paquete.

### Security
- La firma ya no depende del certificado de depuración autogenerado por Android Gradle Plugin.
- El keystore y sus contraseñas quedan fuera del repositorio y deben respaldarse.

### Notas de actualización
- Cambio de firma incompatible con `v2.0` (keystore perdido) y `v2.1` (firmado con debug): si tienes alguna instalada, desinstálala una única vez antes de instalar `v2.2`. Las actualizaciones posteriores firmadas con la misma clave conservarán los datos.

## [2.1] - 2026-12-19

### Added
- Cierre de sesión automático tras 5 minutos en segundo plano.
- Limpieza de la sesión al reabrir la app después de cerrarla o quitarla de recientes.
- `SessionManager` para centralizar la sesión, el timeout y las claves de preferencias.
- `BaseActivity`, `SimplesNotasApp` y `ForegroundTracker` para aplicar el timeout según el ciclo de vida.
- Pruebas unitarias para la expiración de sesión y el contador de primer plano.
- Documentación de arquitectura en `AGENTS.md` y de diseño/plan en `docs/superpowers/`.

### Changed
- Login, registro, lista de notas y edición usan `SessionManager` para leer y guardar la sesión.
- Versión actualizada a `2.1` (`versionCode 3`).

### Fixed
- La sesión ya no queda abierta indefinidamente al cerrar la aplicación o dejarla en segundo plano.

### Security
- Se reduce la ventana en que otra persona puede abrir la app sin contraseña ni biometría después de dejarla en segundo plano.
- La configuración biométrica se conserva al expirar o cerrar sesión.

## [2.0] - 2025-12-29

- Primera release publicada en GitHub (`v2.0`), marcada como pre-release, con el APK `SimplesNotas-v2.0.apk`.

[2.6]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.6
[2.5]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.5
[2.4]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.4
[2.3]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.3
[2.2]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.2
[2.1]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.1
[2.0]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.0
