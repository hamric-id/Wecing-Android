# STILL UNDER DEV

# Wecing App

| Login |
|-----------|
| ![Login Screen](docs/login_screen.png) |

Developed using Android Studio Rabbit 3 2026.2.3 with Kotlin Multiplatform (KMP) approach:
* MVVM + Clean Architecture
* Multi Module
* Jetpack Compose
* Unit & UI Test
* CI
* Koin
* Ktor
* Coroutines + Flow
* Google Sign-In
* Coil3
* ProGuard Rules

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/hamric-id/Wecing-Android.git
```

### 2. Set Up Google Cloud OAuth 2.0 Clients

Go to **Google Cloud Console** → **APIs & Services** → **Credentials** (or **Google Auth Platform** → **Clients**), select your project, and create **two** OAuth 2.0 Client IDs:

1. **Web application** (used as `GID_CLIENT_ID_WEB` in `local.properties` and verified by your backend)

    * Click **Create credentials** → **OAuth client ID** → Application type: **Web application**
    * Enter your **Authorized JavaScript origins** (your domain, e.g., `https://fufufafa.com`)
    * Click **Create** and copy the generated **Client ID**

2. **Android**

    * Click **Create credentials** → **OAuth client ID** → Application type: **Android**
    * **Package name:** Must match your `applicationId` exactly (`com.fufufafa.wecing`)
    * **SHA-1 certificate fingerprint:** Paste your debug SHA-1 (and create a separate Android OAuth client for your release/Play App Signing SHA-1 when publishing)

#### How to Get Your SHA-1 Fingerprint

* **Option A — Gradle `signingReport` (easiest, recommended):** Run this from the project root and copy the `SHA1:` line under the `debug` variant:

  ```bash
  ./gradlew signingReport
  ```

* **Option B — `keytool` (debug keystore):**

  ```bash
  # macOS / Linux
  keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
  
  # Windows
  keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
  ```

* **Release / Play App Signing:**

    * Self-signed release keystore:

      ```bash
      keytool -list -v -keystore <your_keystore.jks> -alias <your_alias>
      ```
    * Google Play Console (if using Play App Signing): Copy the SHA-1 from **App integrity** / **App signing** and create an Android OAuth client for it as well.

### 3. Create `local.properties`

add this line on `local.properties` in the project root (create new if not exist):

```text
API_BASE_URL = your_api_base_url (without https://)
GID_CLIENT_ID_WEB = your_google_oauth_client_id_web
```