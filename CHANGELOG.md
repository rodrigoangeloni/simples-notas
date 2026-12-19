# Changelog

Todos los cambios notables de este proyecto se documentan en este archivo.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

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

[2.1]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.1
[2.0]: https://github.com/rodrigoangeloni/simples-notas/releases/tag/v2.0
