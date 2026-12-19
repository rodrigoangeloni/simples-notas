# Firma de releases

## Keystore de release

El keystore de release vive fuera del repositorio:

- `C:\Users\Rodrigo.DESKTOP-I1TEA6K\keystores\simples-notas-release.jks`
- Alias: `simples-notas`
- Certificado: `CN=Rodrigo Angeloni, O=Simples Notas, C=AR`
- SHA-256 del certificado: `de1603450f24e3130ff6a0a0d063be45e433f5288f1e20cc7fc5a3fd881e85b3`

**Respaldar el keystore y la contraseña en un lugar seguro.** Si se pierden, no se podrán firmar actualizaciones compatibles con las versiones instaladas y habrá que desinstalar la app para instalar una firma nueva.

## Configuración local

`app/build.gradle` lee `keystore.properties` en la raíz del proyecto si existe. Ese archivo está en `.gitignore` y nunca debe commitearse. Formato:

```properties
storeFile=C:/Users/Rodrigo.DESKTOP-I1TEA6K/keystores/simples-notas-release.jks
storePassword=<contraseña>
keyAlias=simples-notas
keyPassword=<contraseña>
```

Sin `keystore.properties`, el build `release` no tiene firma configurada; no publicar artefactos sin verificar la firma.

## Compilar y verificar

```powershell
$env:JAVA_HOME="C:\Users\Rodrigo.DESKTOP-I1TEA6K\AppData\Local\Temp\opencode\jdk21\jdk-21.0.13.1+2"
$env:ANDROID_HOME="C:\Users\Rodrigo.DESKTOP-I1TEA6K\AppData\Local\Android\Sdk"
.\gradlew.bat clean assembleRelease testDebugUnitTest --console=plain
```

Salida: `app/build/outputs/apk/release/app-release.apk`.

Verificar versión y firma antes de publicar:

```powershell
& "$env:ANDROID_HOME\build-tools\36.0.0\aapt.exe" dump badging app\build\outputs\apk\release\app-release.apk | Select-Object -First 1
& "$env:ANDROID_HOME\build-tools\36.0.0\apksigner.bat" verify --print-certs app\build\outputs\apk\release\app-release.apk
Get-FileHash app\build\outputs\apk\release\app-release.apk -Algorithm SHA256
```

La huella `Signer #1 certificate SHA-256 digest` debe ser `de1603450f24e3130ff6a0a0d063be45e433f5288f1e20cc7fc5a3fd881e85b3`.

## Historial de firmas

- `v2.0`: certificado Android Debug `6314e710...b7188` (keystore perdido).
- `v2.1`: certificado Android Debug `fb36fa19...e14a8` (debug.keystore autogenerado; no usar para próximas versiones).
- `v2.2` en adelante: keystore de release propio `de160345...1e85b3`. Mantener esta firma para todas las versiones futuras.
