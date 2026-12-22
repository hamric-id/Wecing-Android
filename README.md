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
* Google Sign In
* Coil3
* ProGuard Rules

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/hamric-id/Wecing-Android.git
```

### 2. Create `local.properties`

add this line on `local.properties` in the project root (create new if not exist):

```text
API_BASE_URL = your_api_base_url (without https://)
GID_CLIENT_ID_WEB = your_google_oauth_client_id_web
```