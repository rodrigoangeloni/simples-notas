---
name: Release Simples Notas
description: Usar cuando se pida publicar una nueva versión o APK de Simples Notas (bump de versión, changelog, renombrar APK versionado, commit, push, tag anotado, GitHub Release, notas de release).
---

# Release de Simples Notas

Método estandarizado para sacar una versión nueva de esta app Android. Complementa a `github-release` con las convenciones y datos propios del repositorio.

## Reglas fijas

- El repo es público y la app la usan terceros: **nunca** incluir en documentación, commit, release notes ni descripciones datos sensibles ni rutas absolutas (rutas locales, nombres de usuario de la PC, rutas de keystore, contraseñas, tokens). La huella SHA-256 del certificado de firma y el SHA-256 del APK son públicas y sí van.
- No commitear `keystore.properties`, `*.jks`, `*.keystore` ni secretos. El build release lee `keystore.properties` de la raíz (ignorado por Git) si existe.
- No reescribir tags publicados ni reutilizar una versión. No publicar con working tree sucio ni tests en rojo.
- Cada versión se publica como release estable `Latest` salvo indicación contraria (`--prerelease` para beta/RC).
- Los mensajes de commit siguen Conventional Commits como el historial del repo (`feat:`, `fix:`, `chore:`, `docs:`).

## Flujo

1. **Revisar cambios pendientes**
   - `git status --short`, `git diff`; verificar que no haya secretos, rutas absolutas ni archivos generados.
   - Commitear la funcionalidad/corrección en commit(s) propios antes del bump.
2. **Elegir versión**
   - Fuente de verdad: `versionCode` y `versionName` en `app/build.gradle`.
   - SemVer: nueva funcionalidad/mejora de seguridad compatible → MINOR; corrección → PATCH; cambio incompatible → MAJOR. En este repo el historial usa `vX.Y` con `versionCode` correlativo (por ejemplo v2.5 = 7, v2.6 = 8). Si hay duda, preguntar antes de publicar.
   - Bump en commit dedicado: `chore: bump version to X.Y (versionCode N)`.
3. **Compilar y verificar el release**
   - Necesita Android SDK vía `ANDROID_HOME` y un JDK compatible con Gradle 8.13 (por ejemplo JDK 21; el JDK del sistema puede no servir). Configurar las variables en la shell, sin escribir rutas absolutas en archivos del repo.
   - `gradlew clean assembleRelease testDebugUnitTest --console=plain` (si `clean` falla por archivos bloqueados: `gradlew --stop` y reintentar).
   - Verificar que `lintVitalRelease` termine sin errores y que pasen los tests unitarios.
   - Con dispositivo conectado, si aplica: instalar `app-release.apk` con `adb install -r` (misma firma conserva datos), comprobar `versionCode`/`versionName` con `adb shell dumpsys package com.rodrigoangeloni.simplesnotas`, y ejecutar la prueba instrumentada `NotesEncryptionInstrumentedTest` si el cambio toca persistencia/cifrado. El APK de test debe firmarse con la misma clave release (usar variables de entorno para las contraseñas, nunca imprimirlas). En MIUI puede requerirse "Instalar vía USB" y "Depuración USB (Configuración de seguridad)".
   - Verificar el APK:
     - `aapt dump badging`: `versionCode` y `versionName` esperados.
     - `apksigner verify --print-certs`: certificado `CN=Rodrigo Angeloni, O=Simples Notas, C=AR`, SHA-256 `de1603450f24e3130ff6a0a0d063be45e433f5288f1e20cc7fc5a3fd881e85b3`.
     - Anotar tamaño y SHA-256 reales del APK a publicar.
   - Renombrar/copiar el artefacto como `SimplesNotas-vX.Y.apk` en `app/build/outputs/apk/release/`.
   - El build no es reproducible byte a byte (metadatos/timestamps): el SHA-256 que va en las notas debe ser el del APK exacto que se sube. No recompilar después sin actualizar el hash.
4. **Actualizar documentación**
   - `CHANGELOG.md`: sección `## [X.Y] - YYYY-MM-DD` en español con secciones Keep a Changelog (Added/Changed/Fixed/Security según corresponda) y link al final.
   - `docs/releases/vX.Y.md`: documento interno (versión, commits incluidos, verificación, artefacto, tamaño, SHA-256, firma, compatibilidad). Sin rutas absolutas ni secretos.
   - `docs/releases/vX.Y-notes.md`: notas públicas breves y orientadas al usuario, con resumen simple de cambios, compatibilidad, instalación/actualización, SHA-256 y link al changelog. Sin datos sensibles ni rutas absolutas.
   - Actualizar `README.md`, `AGENTS.md` o `docs/` si el cambio modifica comportamiento, seguridad o arquitectura.
   - Commit dedicado: `docs: document vX.Y release`.
5. **Commit, push y tag**
   - Verificar `git status --short` limpio.
   - `git push origin main`
   - Tag anotado: `git tag -a vX.Y -m "Release vX.Y"` y `git push origin vX.Y`.
   - Verificar que el tag apunte al commit final: `git show vX.Y --stat`.
6. **Crear el GitHub Release**
   - `gh release create vX.Y app/build/outputs/apk/release/SimplesNotas-vX.Y.apk --verify-tag --latest --title "SimplesNotas vX.Y - <Título>" --notes-file docs/releases/vX.Y-notes.md`
   - Usar `--prerelease` en lugar de `--latest` si corresponde.
7. **Verificar publicación y página web**
   - `gh release view vX.Y --json tagName,name,isDraft,isPrerelease,url,assets` → no draft, `isPrerelease` correcto, asset adjunto.
   - Descargar el asset publicado a una carpeta temporal (`gh release download`) y comparar su SHA-256 con el local; deben coincidir.
   - Confirmar `gh release list --limit 5`.
   - La página web (`site/index.html`, GitHub Pages) toma la última release dinámicamente desde la API de GitHub: **no hardcodear versiones en el HTML**. Después de publicar, verificar que `https://rodrigoangeloni.github.io/simples-notas/` muestre `vX.Y` y que el botón de descarga apunte a `SimplesNotas-vX.Y.apk`; si hubo cambios en `site/`, esperar el deploy de Pages y si hace falta ejecutar el workflow manualmente (`gh workflow run pages.yml`).

## Checklist mínimo

- [ ] Feature/fix commiteado y bump en commit dedicado.
- [ ] `clean assembleRelease testDebugUnitTest` OK; lint vital OK.
- [ ] APK verificado (versión, firma, tamaño, SHA-256) y renombrado `SimplesNotas-vX.Y.apk`.
- [ ] CHANGELOG, `docs/releases/vX.Y.md`, `vX.Y-notes.md` y docs afectadas actualizados sin datos sensibles ni rutas absolutas.
- [ ] Commit de docs, push de `main`, tag anotado `vX.Y` publicado.
- [ ] GitHub Release creado con `--verify-tag`, asset adjunto y hash del asset descargado verificado.
- [ ] Página web verificada mostrando la versión nueva y descargando el APK nuevo.
