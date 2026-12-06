# LogiRuta – AVS.04.02.01 Plataformas y canales de distribución

Proyecto Android (Kotlin + Jetpack Compose) con **dos aplicaciones** generadas del mismo código mediante *product flavors*:

| App | Flavor | applicationId | Distribución |
|---|---|---|---|
| LogiRuta Conductor | `conductor` | `mx.logiruta.conductor` | Interna (APK / canal privado) |
| LogiRuta Cliente | `cliente` | `mx.logiruta.cliente` | Pública (tiendas oficiales) |

## Cómo abrirlo
1. Android Studio (Koala o más reciente) → **Open** → elige la carpeta `LogiRuta`.
2. Si Android Studio ofrece crear/actualizar el *Gradle wrapper*, acepta (el proyecto usa Gradle 8.9 y JDK 17). Espera a que termine **Gradle Sync** (descarga dependencias la primera vez).
3. En **Build Variants** elige `conductorDebug` o `clienteDebug` y ejecuta en emulador.

Usuario de prueba de Conductor: `conductor` / `LogiRuta2026`. Guías de prueba en Cliente: `LR-1001`, `LR-1002`, `LR-1003`.

## Generar el APK (para subirlo a GitHub Releases)
**Desde Android Studio:** *Build → Generate Signed App Bundle / APK → APK*, o simplemente:

```bash
gradle assembleConductorRelease assembleClienteRelease   # o ./gradlew si Android Studio ya creó el wrapper
```
Los archivos quedan en:
- `app/build/outputs/apk/conductor/release/app-conductor-release.apk`
- `app/build/outputs/apk/cliente/release/app-cliente-release.apk`

Sin keystore propio, el APK de *release* se firma con la llave debug (sirve para instalar y probar). Para una firma propia:

```bash
keytool -genkeypair -v -keystore logiruta.jks -alias logiruta -keyalg RSA -keysize 2048 -validity 10000
```
Y define las variables `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` antes de compilar. **Nunca subas el `.jks` al repositorio** (ya está en `.gitignore`).

## Publicar en GitHub Releases
**Manual:** en el repositorio → *Releases → Draft a new release* → crea la etiqueta (por ejemplo `v1.0.0`) → arrastra los dos `.apk` → *Publish release*.

**Automático (CI/CD):** el flujo `.github/workflows/release.yml` compila y publica solo al subir una etiqueta:
```bash
git tag v1.0.0
git push origin v1.0.0
```
Secretos opcionales (Settings → Secrets and variables → Actions): `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Formatos de empaquetado
- **APK**: instalable directamente (distribución interna, enlaces directos, GitHub Releases).
- **AAB** (`bundleClienteRelease`): formato que exige Google Play para apps nuevas.
- **IPA**: solo se genera con Xcode en macOS (este proyecto cubre Android).

## Documentación incluida (`docs/`)
Política de privacidad, ficha de tienda y checklist de validación. `fastlane/Fastfile` es una referencia de automatización hacia Google Play.
