# Security Policy

## Supported Versions

Security updates are applied to the latest state of the `main` branch.

| Version | Supported |
| ------- | --------- |
| `main`  | Yes       |

## Reporting a Vulnerability

Please do **not** report security vulnerabilities through public GitHub issues.

Instead, report suspected vulnerabilities privately via **GitHub Security Advisories** ("Report a vulnerability" under the repository's **Security** tab) or by contacting the maintainer directly (`Oviezibe.official@gmail.com`) with:

- A clear description of the issue and affected files or components
- Steps to reproduce or proof-of-concept details
- Potential impact and suggested remediation (if available)

## Security Architecture & Guidelines

### API Keys & Local Secrets
- Store `GEMINI_API_KEY` exclusively in a gitignored `.env` file at the project root (see `.env.example`), injected at compile time via the Secrets Gradle Plugin.
- Never commit `.env`, `local.properties`, `google-services.json`, `*.jks`, or `*.keystore` files.
- Gemini REST requests authenticate via the `x-goog-api-key` HTTP header over HTTPS (`https://generativelanguage.googleapis.com/`), never via URL query parameters (`?key=`), with HTTP redirects disabled on the authenticated client.
- **Production deployment note:** Embedding an API key inside an Android APK via `BuildConfig` exposes it to static extraction. For public/production distribution, proxy Gemini requests through a backend service or use Firebase AI Logic with Firebase App Check enforcement.

### Android Platform Hardening
- `android:allowBackup="false"` and `android:usesCleartextTraffic="false"` are enforced in `app/src/main/AndroidManifest.xml`.
- `backup_rules.xml` and `data_extraction_rules.xml` explicitly exclude `database` and `sharedpref` domains from cloud backups and device transfers.
- Only `MainActivity` (launcher activity) is exported (`android:exported="true"`).
- Release signing configurations are read strictly from environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`, optional `KEY_ALIAS`) and are never hardcoded in Gradle scripts.
