# NUTIN Forge (Android)

**NUTIN Forge** is a native Kotlin & Jetpack Compose Android studio for transforming raw product ideas into structured technical architectures, 4-stage MVP checklists, and starter data schemas—powered by the Gemini API with an offline-first local simulation engine and Room persistence.

## Features

- **Generative Blueprint Forge (`ForgeTab`)**
  - Describe a concept, choose a target stack focus (`Android/Compose`, `Web/HTML`, `Flutter`, `Python API`), and generate a project name, tagline, 4-stage MVP roadmap, and starter database/object schema.
  - Supports **Gemini Live AI Engine** (via Retrofit + Moshi structured JSON output) and **Instant Local Engine** fallback when offline or running without an API key.
- **Persistent Project Library (`BlueprintsTab`)**
  - Automatically stores generated blueprints locally in SQLite via **Room**.
  - Interactive 4-stage MVP progress checklist with per-stage completion tracking, progress bar, and project deletion.
- **Daily Creator Sparks (`SparksTab`)**
  - Curated starter architecture templates that can be remixed directly into the Forge generator with one tap.

## Architecture

NUTIN Forge follows unidirectional data flow with **MVVM**, **Kotlin Coroutines / Flow**, and **Jetpack Compose (Material 3)**:

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Compose UI tabs (Forge, Blueprints, Sparks) & navigation
├── api/
│   ├── GeminiModels.kt              # Moshi DTOs for Gemini requests & forged JSON payloads
│   └── RetrofitClient.kt            # HTTPS Retrofit/OkHttp client with header-based API auth
├── data/
│   ├── AppDatabase.kt               # Room database singleton ("blueprint_database")
│   ├── Blueprint.kt                 # Room @Entity for blueprints & 4-stage checklist state
│   ├── BlueprintDao.kt              # Reactive Flow queries, insert, update, delete
│   └── BlueprintRepository.kt       # Repository abstraction over BlueprintDao
├── service/
│   └── GeminiForgeService.kt        # Flow-based Gemini forge engine + local simulation fallback
└── ui/
    ├── ForgeViewModel.kt            # StateFlow management, job cancellation & Room sync
    └── theme/                       # Material 3 dark theme, palette, and typography
```

### Key Libraries & Tooling

- **UI:** Jetpack Compose, Material 3, Edge-to-Edge `ComponentActivity`
- **State & Concurrency:** `ViewModel`, `StateFlow`, `Kotlin Coroutines`
- **Persistence:** Room (`ksp` compiler)
- **Networking & Serialization:** Retrofit 2, OkHttp 4, Moshi (`@JsonClass` codegen)
- **Secrets Management:** Google Secrets Gradle Plugin (`.env` / `.env.example`)
- **Testing:** JUnit 4, Robolectric, Compose UI Test, Roborazzi screenshot testing

## Security & Privacy

- **Header-only API Authentication:** The Gemini API key is passed via the `x-goog-api-key` HTTP header over HTTPS (`https://generativelanguage.googleapis.com/`), never in URL query strings, with HTTP redirects disabled (`followRedirects(false)`, `followSslRedirects(false)`).
- **Backup & Transport Hardening:** `AndroidManifest.xml` enforces `android:allowBackup="false"` and `android:usesCleartextTraffic="false"`, backed by explicit `database` and `sharedpref` exclusions in `backup_rules.xml` and `data_extraction_rules.xml`.
- **Sanitized Error Fallback:** Network/HTTP exceptions fall back to the local blueprint generator without surfacing raw exception messages or credentials in UI state or persisted Room records.
- **No Committed Secrets:** `.gitignore` excludes `.env`, `.env.*` (except `.env.example`), `local.properties`, `google-services.json`, `*.jks`, and `*.keystore`.
- **Production Note:** Client-bundled API keys in `BuildConfig` can be extracted from distributed APKs. For public release builds, proxy Gemini requests behind your own server or Firebase AI Logic + App Check. See [SECURITY.md](SECURITY.md) for details.

## Android Studio Setup

### Prerequisites
- **Android Studio** (supporting AGP `9.1.1`, Kotlin `2.2.10`, and Compile SDK `36`)
- **JDK 17+** (JDK 21 recommended)

### Steps
1. Clone this repository and open the root directory in **Android Studio**.
2. Allow Android Studio to sync Gradle dependencies (it reads `gradle/libs.versions.toml`).
3. Optional — to enable live Gemini generation instead of the built-in local simulation mode:
   ```bash
   cp .env.example .env
   ```
   Edit `.env` and set `GEMINI_API_KEY` to your Gemini API key.
4. Select a device or emulator (API 24+) and click **Run**.

### Release Signing (Environment Variables Only)
Release signing is configured conditionally in `app/build.gradle.kts` via environment variables:
- `KEYSTORE_PATH` — path to your `.jks` / `.keystore` file
- `STORE_PASSWORD` — keystore password
- `KEY_PASSWORD` — key password
- `KEY_ALIAS` — optional (defaults to `upload`)

## License

This project is licensed under the [MIT License](LICENSE).
