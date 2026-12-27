# AGENTS.md

## Project
Single-module Android app (`:app`) in pure Java (no Kotlin): offline local notes with local users and optional biometric login.
Package `com.rodrigoangeloni.simplesnotas`. `minSdk 28`, `compileSdk`/`targetSdk 36`, Java 11, AGP 8.13.2, Gradle 8.13.
UI is XML layouts + `findViewById` (no Compose, ViewBinding, Room, or DI). App entry point is `MainActivity`, which routes to `WelcomeActivity` or `NotesListActivity` based on saved session.

## Commands
Use the Gradle wrapper from repo root (`./gradlew`; on Windows `gradlew.bat`):
- Build debug APK: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- Instrumented tests (needs device/emulator): `./gradlew connectedDebugAndroidTest`

No `local.properties` is committed; Gradle needs the Android SDK via `ANDROID_HOME`/Android Studio. There is no CI or lint/format config. Unit tests live in `app/src/test`; instrumented tests in `app/src/androidTest` include `NotesEncryptionInstrumentedTest` (requires a device/emulator). Version catalog is `gradle/libs.versions.toml`.

## Architecture and gotchas
- MVVM without frameworks: Activities → `*ViewModel` (`AndroidViewModel` + `MutableLiveData`) → `NotesRepository`/`UserRepository` → `DatabaseHelper`.
- Repositories run each DB call on a single-thread `ExecutorService` and post callbacks to the main thread; ViewModels then call `LiveData.setValue`. Keep DB access inside repositories/background executor, never on the UI thread.
- Persistence is raw SQLite (`SimplesNotas.db`, version 1) in `DatabaseHelper`, with tables `Usuarios` and `Notas`. `onUpgrade` drops both tables — bumping `DATABASE_VERSION` wipes all data; add explicit migrations if data must survive.
- User isolation: `Notas.id_usuario` references the logged-in user; `NotesListActivity`/`NoteEditActivity` read the current user ID from prefs.
- Session data lives in SharedPreferences `SimplesNotasPrefs`; keys and timeout logic live in `SessionManager`. The session expires after 5 minutes in background (`SimplesNotasApp` records background time; `BaseActivity` redirects to `WelcomeActivity` on timeout) and is cleared on a fresh launcher start (`MainActivity`). All UI activities except `MainActivity` must extend `BaseActivity` to enforce the timeout. `SessionManager.clearSession` removes only session keys and preserves biometric prefs (`biometric_enabled`, `biometric_user_id`).
- Passwords are stored as salted SHA-256 (Base64) in `Usuarios` (`contrasena`, `salt`). Changing the hash format requires handling existing accounts.
- Notes (`Notas.titulo`, `Notas.contenido`) are encrypted at rest as `enc:v1:` + Base64(IV + ciphertext + tag) using AES-256/GCM with a non-exportable key in Android Keystore (alias `simples_notas_notes_key`). Legacy plaintext rows without the prefix are read as-is. If encryption fails, `insertNota`/`updateNota` return `false` instead of storing plaintext.
- `NoteEditActivity` expects intent extra `"note_id"` (`-1` means create a new note).
- All user-facing text is Spanish and mostly hardcoded in layouts/Java (`strings.xml` only has `app_name`). Keep new UI copy in Spanish.

## Release workflow

Every new version/release must follow the project skill `release-simples-notas` (`.opencode/skills/release-simples-notas/SKILL.md`). Mandatory points:
- Bump `versionCode`/`versionName` in `app/build.gradle` in its own commit (`chore: bump version to X.Y (versionCode N)`).
- Update `CHANGELOG.md`, `docs/releases/vX.Y.md`, `docs/releases/vX.Y-notes.md`, and affected docs; build and test the release (`clean assembleRelease testDebugUnitTest`), verify signature/version/hash, and rename the asset `SimplesNotas-vX.Y.apk`.
- Commit, push `main`, push annotated tag `vX.Y`, create the GitHub Release with `--verify-tag`, and verify the downloaded asset hash.
- The website (`site/index.html`, GitHub Pages) reads the latest release dynamically from the GitHub API: never hardcode a version in the HTML. After publishing, verify the site shows `vX.Y` and its download button points to `SimplesNotas-vX.Y.apk`; wait for the Pages workflow if `site/` changed.
- The repo is public and the app is shared with third parties: never put sensitive data or absolute local paths in docs, commits, release notes, or descriptions (no local usernames, keystore paths, passwords, tokens). Never commit `keystore.properties`, keystores, or secrets. The signing certificate SHA-256 fingerprint and APK SHA-256 are public and belong in release notes.
- The project-local Playwright MCP (`opencode.json`, ignored by Git) is available only in this project for viewing and testing the GitHub Pages site (`site/`); do not commit `opencode.json`. Use the shell, git, `gh`, and `adb` for the rest of the workflow.
