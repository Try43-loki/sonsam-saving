# Sonsam Saving — Technical Guide (Android)

> **Audience:** Beginners learning Android, Jetpack Compose, and API integration.  
> **Project:** Personal finance app (income/expense tracking, transfers, analytics, push notifications).  
> **Backend:** REST API at `https://sansom-saving-api.onrender.com/api/`

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Project Structure](#2-project-structure)
3. [Libraries & Packages](#3-libraries--packages)
4. [Step-by-Step: How to Set Up and Use Each Library](#4-step-by-step-how-to-set-up-and-use-each-library)
5. [API Integration Flow](#5-api-integration-flow)
6. [End-to-End Data Flow (API → UI)](#6-end-to-end-data-flow-api--ui)
7. [Quick Reference: Important Files](#7-quick-reference-important-files)

---

## 1. Introduction

### What is Sonsam Saving?

Sonsam Saving is an Android app that helps users:

- Track **income** and **expenses** by category
- View **dashboard** balance and monthly summary
- **Send money** to other accounts (with QR scan)
- See **analytics** (charts, trends, weekly reports)
- Manage **profile**, **categories**, and **notifications**
- Receive **push notifications** (transfers, low balance, monthly report)

### Tech stack (high level)


| Layer         | Technology                          |
| ------------- | ----------------------------------- |
| Language      | Kotlin                              |
| UI            | Jetpack Compose + Material 3        |
| Architecture  | MVI-style (State + Intent + Effect) |
| Navigation    | Navigation Compose                  |
| Networking    | Retrofit + OkHttp + Gson            |
| Local storage | DataStore (JWT tokens)              |
| Push          | Firebase Cloud Messaging (FCM)      |
| DI            | Manual (`ServiceLocator`)           |


### Architecture pattern

The app follows a **layered architecture**:

```
UI (Compose Screens)
    ↓ intents / observes state
ViewModel (MVI)
    ↓ calls repository
Repository (interface)
    ↓ implemented by
MockFinanceRepository  OR  ApiFinanceRepository
    ↓
Retrofit API services → Backend
```

**Why layers?**

- **UI** only draws what the ViewModel gives it — no direct HTTP calls in Composables.
- **ViewModel** holds screen state and reacts to user actions.
- **Repository** hides whether data comes from mock or real API.
- **DTO → Domain mapping** keeps API JSON shapes separate from what the UI uses.

---

## 2. Project Structure

Root folder: `sonsam-app/`

```
sonsam-app/
├── app/
│   ├── build.gradle.kts          # App dependencies & Android config
│   ├── google-services.json      # Firebase config (not in git — get from backend team)
│   └── src/main/
│       ├── AndroidManifest.xml   # Permissions, Application class, FCM service
│       └── java/com/example/sonam_saving/
│           ├── MainActivity.kt
│           ├── SonamSavingApplication.kt
│           │
│           ├── core/             # Shared utilities
│           │   ├── base/BaseViewModel.kt
│           │   ├── event/DataRefreshBus.kt
│           │   ├── result/Result.kt
│           │   └── session/SessionManager.kt
│           │
│           ├── data/             # Data layer
│           │   ├── local/        # TokenStore, DataStore keys
│           │   ├── mock/         # Mock data & MockFinanceRepository
│           │   ├── remote/       # Retrofit, DTOs, API services, mappers
│           │   └── repository/   # ApiFinanceRepository, AuthRepository, PushRepository
│           │
│           ├── domain/           # Business models & repository interfaces
│           │   ├── model/FinanceModels.kt
│           │   └── repository/FinanceRepository.kt
│           │
│           ├── di/
│           │   └── ServiceLocator.kt   # Manual dependency injection
│           │
│           ├── navigation/
│           │   ├── AppNavigation.kt    # Auth vs Main app
│           │   └── MainNavigation.kt   # Bottom tabs + sub-screens
│           │
│           ├── presentation/     # UI + ViewModels (by feature)
│           │   ├── auth/
│           │   ├── dashboard/
│           │   ├── transaction_list/
│           │   ├── transfer/
│           │   └── ...
│           │
│           ├── push/
│           │   └── SonsamMessagingService.kt
│           │
│           └── ui/               # Theme & reusable Compose components
│               ├── components/SonamComponents.kt
│               └── theme/
│
├── gradle/
│   └── libs.versions.toml        # Central version catalog for dependencies
├── build.gradle.kts              # Root Gradle (plugins)
└── settings.gradle.kts
```

### Folder responsibilities


| Folder                | Purpose                                | Example files                                        |
| --------------------- | -------------------------------------- | ---------------------------------------------------- |
| `core/`               | App-wide helpers                       | `Result.kt`, `BaseViewModel.kt`, `DataRefreshBus.kt` |
| `data/local/`         | Persist tokens locally                 | `TokenStore.kt`, `AppPreferences.kt`                 |
| `data/remote/api/`    | Retrofit interfaces (one per API area) | `TransactionApiService.kt`                           |
| `data/remote/dto/`    | JSON models from API                   | `FinanceDtos.kt`                                     |
| `data/remote/mapper/` | Convert DTO → domain                   | `FinanceMappers.kt`                                  |
| `data/repository/`    | Call API + map results                 | `ApiFinanceRepository.kt`                            |
| `domain/model/`       | Clean models for UI/logic              | `FinanceModels.kt`                                   |
| `domain/repository/`  | Contracts ViewModels depend on         | `FinanceRepository.kt`                               |
| `presentation/*/`     | Screen + ViewModel + Contract          | `DashboardScreen.kt`, `DashboardViewModel.kt`        |
| `di/`                 | Wire dependencies                      | `ServiceLocator.kt`                                  |


---

## 3. Libraries & Packages

Dependencies are managed in **two Gradle files**. Beginners should understand both:


| File                                  | Purpose                                                               |
| ------------------------------------- | --------------------------------------------------------------------- |
| `**gradle/libs.versions.toml`**       | Version catalog — defines library names, versions, and Gradle plugins |
| `**build.gradle.kts**` (project root) | Declares plugins with `apply false` (shared across modules)           |
| `**app/build.gradle.kts**`            | Applies plugins + `implementation(...)` dependencies for the app      |


After editing either file → **Sync Project with Gradle Files** in Android Studio.

---

### 3.0 Full Gradle reference (all libraries in this project)

#### A. Version catalog — `gradle/libs.versions.toml`

```toml
[versions]
agp = "9.1.1"
kotlin = "2.2.10"
composeBom = "2024.09.00"
lifecycleRuntimeKtx = "2.10.0"
activityCompose = "1.13.0"
navigationCompose = "2.7.7"
datastore = "1.0.0"
retrofit = "2.9.0"
gson = "2.10.1"
okhttp = "4.11.0"
kotlinxSerialization = "1.6.3"
camerax = "1.4.2"
mlkitBarcode = "17.3.0"
googleServices = "4.4.2"
firebaseBom = "33.7.0"

[libraries]
# Compose (versions come from compose-bom platform)
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

# DataStore
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# Networking
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
gson = { group = "com.google.code.gson", name = "gson", version.ref = "gson" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }

# Serialization
kotlinx-serialization = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }

# CameraX (QR scanning)
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "camerax" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "camerax" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "camerax" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "camerax" }

# ML Kit barcode
mlkit-barcode-scanning = { group = "com.google.mlkit", name = "barcode-scanning", version.ref = "mlkitBarcode" }

# Firebase
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-messaging = { group = "com.google.firebase", name = "firebase-messaging" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

#### B. Root project — `build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
}
```

`apply false` means: register the plugin here, but only **activate** it inside `app/build.gradle.kts`.

#### C. App module — `app/build.gradle.kts` (plugins + Android block)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)   // required for Firebase
}

android {
    namespace = "com.example.sonam_saving"
    compileSdk { version = release(36) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "com.example.sonam_saving"
        minSdk = 29
        targetSdk = 36
    }

    buildFeatures {
        compose = true    // enables Jetpack Compose
    }
}
```

#### D. App module — `app/build.gradle.kts` (all dependencies)

```kotlin
dependencies {
    // --- Core Android ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // --- Jetpack Compose + Material 3 ---
    implementation(platform(libs.androidx.compose.bom))   // BOM locks Compose versions
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")

    // --- Navigation ---
    implementation(libs.androidx.navigation.compose)

    // --- DataStore (JWT token) ---
    implementation(libs.androidx.datastore.preferences)

    // --- Retrofit & Networking ---
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // --- Kotlinx Serialization ---
    implementation(libs.kotlinx.serialization)

    // --- CameraX + ML Kit (QR scanning) ---
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode.scanning)

    // --- Firebase Cloud Messaging ---
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}
```

#### E. Master table — library → Gradle → usage


| Library                | `libs.versions.toml` alias           | `app/build.gradle.kts`                                | Used in project for               |
| ---------------------- | ------------------------------------ | ----------------------------------------------------- | --------------------------------- |
| Jetpack Compose        | `androidx-compose-*`                 | `platform(libs.androidx.compose.bom)` + ui/material3  | All screens                       |
| Material 3             | `androidx-compose-material3`         | `implementation(libs.androidx.compose.material3)`     | Theme, buttons, cards             |
| ViewModel Compose      | *(inline version)*                   | `lifecycle-viewmodel-compose:2.10.0`                  | `viewModel()` in Composables      |
| Navigation Compose     | `androidx-navigation-compose`        | `implementation(libs.androidx.navigation.compose)`    | `AppNavigation`, `MainNavigation` |
| DataStore              | `androidx-datastore-preferences`     | `implementation(libs.androidx.datastore.preferences)` | `TokenStore`                      |
| Retrofit               | `retrofit`, `retrofit-gson`          | `implementation(libs.retrofit)`                       | API services                      |
| OkHttp                 | `okhttp`, `okhttp-logging`           | `implementation(libs.okhttp)`                         | Auth interceptor, logging         |
| Gson                   | `gson`                               | `implementation(libs.gson)`                           | JSON parsing                      |
| **CameraX**            | `androidx-camera-`*                  | 4× `implementation(libs.androidx.camera.*)`           | `ScanQrScreen` camera preview     |
| **ML Kit Barcode**     | `mlkit-barcode-scanning`             | `implementation(libs.mlkit.barcode.scanning)`         | QR decode                         |
| Firebase Messaging     | `firebase-bom`, `firebase-messaging` | `platform` + `implementation`                         | Push notifications                |
| Google Services plugin | `google-services` (plugins)          | `alias(libs.plugins.google.services)`                 | Reads `google-services.json`      |


---

### 3.1 Jetpack Compose + Material 3 (UI)

**What it does:** Declarative UI — you describe *what* the screen looks like; Compose redraws when state changes.

**Gradle setup:**

```toml
# gradle/libs.versions.toml
composeBom = "2024.09.00"
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
```

```kotlin
// app/build.gradle.kts
plugins { alias(libs.plugins.kotlin.compose) }

android { buildFeatures { compose = true } }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
}
```

**Key files:**


| File                               | Role                          |
| ---------------------------------- | ----------------------------- |
| `app/build.gradle.kts`             | Enables `compose = true`      |
| `ui/theme/Theme.kt`                | Colors, typography            |
| `ui/components/SonamComponents.kt` | Reusable buttons, cards, rows |
| `presentation/*/ *Screen.kt`       | Feature screens               |


**How screens observe data:**

```kotlin
val state by viewModel.state.collectAsStateWithLifecycle()

when {
    state.isLoading -> CircularProgressIndicator()
    state.error != null -> Text(state.error!!)
    else -> DashboardContent(state = state, ...)
}
```

---

### 3.2 Navigation Compose

**What it does:** Navigate between screens (Login → Main → Transfer, etc.).

**Gradle setup:**

```toml
# gradle/libs.versions.toml
navigationCompose = "2.7.7"
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.androidx.navigation.compose)
}
```

**Key files:**


| File                           | Role                                          |
| ------------------------------ | --------------------------------------------- |
| `navigation/AppNavigation.kt`  | Root: Login / Register / Main                 |
| `navigation/MainNavigation.kt` | Tabs: Home, Transactions, Analytics, Settings |
| `navigation/MainRoutes.kt`     | Route string constants                        |


**Example route:**

```kotlin
// MainRoutes.kt
const val TRANSFER = "transfer"

// MainNavigation.kt
composable(MainRoutes.TRANSFER) {
    TransferScreen(onBack = { navController.popBackStack() })
}
```

---

### 3.3 ViewModel + Lifecycle (MVI)

**What it does:** Survives rotation; holds UI state; runs coroutines safely.

**Gradle setup:**

```toml
# gradle/libs.versions.toml
lifecycleRuntimeKtx = "2.10.0"
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
}
```

**Key files:**


| File                            | Role                                              |
| ------------------------------- | ------------------------------------------------- |
| `core/base/BaseViewModel.kt`    | Shared `state`, `effect`, `handleIntent()`        |
| `presentation/*/ *ViewModel.kt` | Feature logic                                     |
| `presentation/*/ *Contract.kt`  | `State`, `Intent`, `Effect` types (some features) |


**MVI pattern in this project:**


| Piece      | Meaning               | Example                                     |
| ---------- | --------------------- | ------------------------------------------- |
| **State**  | What UI shows now     | `DashboardState(isLoading, balance, error)` |
| **Intent** | User or system action | `DashboardIntent.Refresh`                   |
| **Effect** | One-time events       | Navigate, show toast                        |


---

### 3.4 Retrofit + OkHttp + Gson (Networking)

**What it does:**

- **Retrofit** — turns HTTP endpoints into Kotlin `suspend` functions
- **OkHttp** — HTTP client; adds auth header, logging, timeouts
- **Gson** — JSON ↔ Kotlin objects

**Gradle setup:**

```toml
# gradle/libs.versions.toml
[versions]
retrofit = "2.9.0"
gson = "2.10.1"
okhttp = "4.11.0"

[libraries]
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
gson = { group = "com.google.code.gson", name = "gson", version.ref = "gson" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
}
```

**Key files:**


| File                                  | Role                       |
| ------------------------------------- | -------------------------- |
| `data/remote/ApiConfig.kt`            | `BASE_URL`                 |
| `data/remote/RetrofitClient.kt`       | Builds Retrofit + OkHttp   |
| `data/remote/GsonProvider.kt`         | Custom date/time parsing   |
| `data/remote/api/*ApiService.kt`      | Endpoint definitions       |
| `data/remote/envelope/ApiEnvelope.kt` | Standard API wrapper       |
| `data/remote/envelope/safeApiCall.kt` | Safe call + error handling |


**API response shape (envelope):**

Every backend response looks like:

```json
{
  "statusCode": 200,
  "message": "Success",
  "data": { ... }
}
```

Kotlin model: `ApiEnvelope<T>` in `ApiEnvelope.kt`.

---

### 3.5 DataStore (Token storage)

**What it does:** Stores JWT access token locally (encrypted preferences on device).

**Gradle setup:**

```toml
# gradle/libs.versions.toml
datastore = "1.0.0"
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.androidx.datastore.preferences)
}
```

**Key files:**


| File                                            | Role                                      |
| ----------------------------------------------- | ----------------------------------------- |
| `data/local/AppPreferences.kt`                  | DataStore instance + key names            |
| `data/local/TokenStore.kt`                      | `saveToken()`, `getToken()`, `clearAll()` |
| `data/remote/interceptor/AuthInterceptor.kt`    | Adds `Authorization: Bearer <token>`      |
| `data/remote/interceptor/TokenAuthenticator.kt` | Handles 401 / refresh failure             |


---

### 3.6 Firebase Cloud Messaging (Push)

**What it does:** Receives push notifications; registers device token with backend.

**Gradle setup:**

```toml
# gradle/libs.versions.toml
googleServices = "4.4.2"
firebaseBom = "33.7.0"
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-messaging = { group = "com.google.firebase", name = "firebase-messaging" }

[plugins]
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

```kotlin
// build.gradle.kts (root)
plugins { alias(libs.plugins.google.services) apply false }

// app/build.gradle.kts
plugins { alias(libs.plugins.google.services) }

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}
```

**Required file:** `app/google-services.json` (download from Firebase Console or backend team).

**Key files:**


| File                                | Role                                            |
| ----------------------------------- | ----------------------------------------------- |
| `app/google-services.json`          | Firebase project config (required)              |
| `app/build.gradle.kts`              | `google-services` plugin + `firebase-messaging` |
| `push/SonsamMessagingService.kt`    | `onNewToken`, `onMessageReceived`               |
| `data/repository/PushRepository.kt` | `POST /devices`, `POST /devices/unregister`     |
| `AndroidManifest.xml`               | `POST_NOTIFICATIONS`, FCM service               |


---

### 3.7 CameraX + ML Kit (QR scanning)

**What it does:** Scan QR codes on the transfer screen to fill receiver account number.

CameraX provides the **camera preview**; ML Kit **decodes the barcode** from each frame.

**Gradle setup:**

```toml
# gradle/libs.versions.toml
camerax = "1.4.2"
mlkitBarcode = "17.3.0"

androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "camerax" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "camerax" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "camerax" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "camerax" }
mlkit-barcode-scanning = { group = "com.google.mlkit", name = "barcode-scanning", version.ref = "mlkitBarcode" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode.scanning)
}
```


| CameraX artifact            | Role                                               |
| --------------------------- | -------------------------------------------------- |
| `camera-core`               | Core CameraX API                                   |
| `camera-camera2`            | Camera2 backend (actual device camera)             |
| `camera-lifecycle`          | Binds camera to `LifecycleOwner` (auto start/stop) |
| `camera-view`               | `PreviewView` Composable/view for live preview     |
| `barcode-scanning` (ML Kit) | Reads QR/barcode from `ImageProxy` frames          |


**AndroidManifest permission** (required at runtime too):

```xml
<!-- app/src/main/AndroidManifest.xml -->
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera.any" android:required="false" />
```

**How to add CameraX to a new project (step-by-step):**

1. Add version + library entries to `gradle/libs.versions.toml` (see above).
2. Add the 5 `implementation(...)` lines to `app/build.gradle.kts`.
3. Sync Gradle.
4. Add `CAMERA` permission in `AndroidManifest.xml`.
5. Request runtime permission in Compose before opening camera (see `ScanQrScreen.kt`).
6. Use `ProcessCameraProvider`, `Preview`, and `ImageAnalysis` with ML Kit `BarcodeScanning`.

**Key files:**


| File                                      | Role                              |
| ----------------------------------------- | --------------------------------- |
| `presentation/qr_scanner/ScanQrScreen.kt` | Camera preview + barcode analyzer |
| `AndroidManifest.xml`                     | `CAMERA` permission               |


---

## 4. Step-by-Step: How to Set Up and Use Each Library

### 4.1 First-time project setup

1. **Install Android Studio** (with Android SDK 36).
2. **Clone/open** `sonsam-app`.
3. **Add Firebase config:**
  - Place `google-services.json` in `app/google-services.json`
  - Package name must be `com.example.sonam_saving`
4. **Sync Gradle** (Android Studio: *File → Sync Project with Gradle Files*).
5. **Run** on emulator or physical device.

---

### 4.2 Configure API base URL

**File:** `data/remote/ApiConfig.kt`

```kotlin
object ApiConfig {
    const val BASE_URL = "https://sansom-saving-api.onrender.com/api/"
}
```

**Rules:**

- Must end with `/`
- Production uses **HTTPS**
- Local dev options are documented in comments inside the file

**Related file:** `data/remote/RetrofitClient.kt` — reads `ApiConfig.BASE_URL` and sets **60s timeout** (Render cold start).

---

### 4.3 Switch mock data vs real API

**File:** `data/mock/MockUiConfig.kt`

```kotlin
object MockUiConfig {
    const val USE_MOCK_DATA = false      // true = fake data, no network
    const val SKIP_AUTH_FOR_PREVIEW = false  // true = skip login screen
}
```


| Flag                           | When to use                     |
| ------------------------------ | ------------------------------- |
| `USE_MOCK_DATA = true`         | UI design / offline demo        |
| `USE_MOCK_DATA = false`        | Normal development with backend |
| `SKIP_AUTH_FOR_PREVIEW = true` | Jump straight to Home tab       |


**Wiring:** `di/ServiceLocator.kt` picks `MockFinanceRepository` or `ApiFinanceRepository`.

---

### 4.4 Add a new API endpoint (checklist)

Example: add `GET /reports/custom`.

**Step 1 — DTO** (`data/remote/dto/finance/FinanceDtos.kt`)

```kotlin
data class CustomReportDto(val total: String)
```

**Step 2 — Domain model** (`domain/model/FinanceModels.kt`)

```kotlin
data class CustomReport(val total: BigDecimal)
```

**Step 3 — Mapper** (`data/remote/mapper/FinanceMappers.kt`)

```kotlin
fun CustomReportDto.toDomain() = CustomReport(total = money(total))
```

**Step 4 — Retrofit service** (`data/remote/api/ReportApiService.kt`)

```kotlin
@GET("reports/custom")
suspend fun getCustom(): ApiEnvelope<CustomReportDto>
```

**Step 5 — Repository interface** (`domain/repository/FinanceRepository.kt`)

```kotlin
suspend fun getCustomReport(): Result<CustomReport>
```

**Step 6 — Repository implementation** (`data/repository/ApiFinanceRepository.kt`)

```kotlin
override suspend fun getCustomReport(): Result<CustomReport> =
    safeApiCall { reportApi.getCustom() }.mapSuccess { it.toDomain() }
```

**Step 7 — ViewModel + Screen** — call repository, update state, display in Compose.

**Step 8 — If Retrofit service is new** — expose it in `RetrofitClient.kt` and inject in `ServiceLocator.kt`.

---

### 4.5 Authentication setup (required files)


| Step | File                    | What happens                            |
| ---- | ----------------------- | --------------------------------------- |
| 1    | `AuthApiService.kt`     | Login/register/reset endpoints          |
| 2    | `AuthRepository.kt`     | Calls API, saves token via `TokenStore` |
| 3    | `AuthInterceptor.kt`    | Attaches JWT to protected requests      |
| 4    | `TokenAuthenticator.kt` | Clears session on 401                   |
| 5    | `AppNavigation.kt`      | Shows Login if no token                 |
| 6    | `LoginViewModel.kt`     | Handles login form                      |


**Public endpoints (no token):** paths containing `/auth/login`, `/auth/register`, etc. — see `AuthInterceptor.kt`.

---

### 4.6 Push notifications setup (required files)


| Step | File                        | Action                                     |
| ---- | --------------------------- | ------------------------------------------ |
| 1    | `app/google-services.json`  | Add from Firebase / backend team           |
| 2    | `build.gradle.kts` (root)   | `google-services` plugin `apply false`     |
| 3    | `app/build.gradle.kts`      | Apply plugin + `firebase-messaging`        |
| 4    | `DeviceApiService.kt`       | Register/unregister FCM token              |
| 5    | `PushRepository.kt`         | Get FCM token + call API                   |
| 6    | `SonsamMessagingService.kt` | Handle incoming pushes                     |
| 7    | `SonamSavingApplication.kt` | Create notification channel                |
| 8    | `MainActivity.kt`           | Request `POST_NOTIFICATIONS` (Android 13+) |
| 9    | `AppNavigation.kt`          | Register token after login                 |
| 10   | `SettingsViewModel.kt`      | Unregister on logout                       |


---

## 5. API Integration Flow

### 5.1 App startup

```
SonamSavingApplication.onCreate()
    → ServiceLocator.init(context)
    → SonsamMessagingService.ensureChannel(context)

MainActivity.onCreate()
    → setContent { AppNavigation() }

AppNavigation
    → observes TokenStore.getToken()
    → if token == null → Login
    → else → Main (tabs)
    → if logged in → PushRepository.registerCurrentToken()
```

### 5.2 Login flow

```
LoginScreen
    → user taps Login
    → LoginViewModel.handleIntent(LoginIntent.Submit)
    → AuthRepository.login(email, password)
    → AuthApiService POST auth/login
    → safeApiCall unwraps envelope
    → TokenStore.saveToken(jwt)
    → AppNavigation sees token → navigates to Main
    → register FCM device token (POST /devices)
```

### 5.3 Authenticated request flow

```
ViewModel calls repository.getAccount()
    → ApiFinanceRepository.getAccount()
    → safeApiCall { accountApi.getAccount() }
    → OkHttp AuthInterceptor adds "Authorization: Bearer <token>"
    → Retrofit GET https://.../api/account/me
    → Gson parses ApiEnvelope<AccountDto>
    → map DTO to AccountInfo (domain)
    → return Result.Success(domainModel)
    → ViewModel updates state
    → Compose recomposes UI
```

### 5.4 Error handling


| Result type           | Meaning                       | Typical UI action                 |
| --------------------- | ----------------------------- | --------------------------------- |
| `Result.Success`      | OK                            | Show data                         |
| `Result.Error`        | Validation / server / network | Show error message                |
| `Result.Unauthorized` | 401                           | Force logout via `SessionManager` |
| `Result.Loading`      | In progress                   | Show spinner                      |


**Network errors** (no connection, timeout) are caught in `safeApiCall.kt` as `Result.Error` with message like `"Network error: ..."`.

### 5.5 Session expiry (401)

```
API returns 401
    → TokenAuthenticator runs
    → clears token
    → SessionManager.emitUnauthorized()
    → AppNavigation navigates to Login
```

### 5.6 Data refresh after mutations

When user creates/updates/deletes a transaction or sends a transfer:

```
ApiFinanceRepository.createTransaction(...) success
    → DataRefreshBus.notifyChanged()
    → DashboardViewModel / TransactionListViewModel / AnalyticsViewModel
       observe bus and silently reload
```

**File:** `core/event/DataRefreshBus.kt`

---

## 6. End-to-End Data Flow (API → UI)

This section walks through a **concrete example**: loading the **Dashboard (Home)** screen.

### 6.1 Diagram (overview)

```mermaid
sequenceDiagram
    participant User
    participant DashboardScreen
    participant DashboardViewModel
    participant FinanceRepository
    participant ApiFinanceRepository
    participant Retrofit
    participant Backend

    User->>DashboardScreen: Opens Home tab
    DashboardScreen->>DashboardViewModel: init / observe state
    DashboardViewModel->>FinanceRepository: getUserProfile()
    DashboardViewModel->>FinanceRepository: getAccount()
    DashboardViewModel->>FinanceRepository: getDashboardSummary()
    DashboardViewModel->>FinanceRepository: getRecentTransactions()

    FinanceRepository->>ApiFinanceRepository: (implementation)
    ApiFinanceRepository->>Retrofit: safeApiCall + ApiService
    Retrofit->>Backend: GET /users/me, /account/me, ...
    Backend-->>Retrofit: JSON envelope
    Retrofit-->>ApiFinanceRepository: DTOs
    ApiFinanceRepository-->>DashboardViewModel: Result + domain models
    DashboardViewModel-->>DashboardScreen: DashboardState updated
    DashboardScreen-->>User: Balance, summary, recent list
```



### 6.2 Step-by-step (file by file)

#### Step 1 — UI triggers load

**File:** `presentation/dashboard/DashboardScreen.kt`

- Composable creates or receives `DashboardViewModel`
- Collects `viewModel.state` with `collectAsStateWithLifecycle()`
- Renders loading / error / content based on `state`

#### Step 2 — ViewModel loads data

**File:** `presentation/dashboard/DashboardViewModel.kt`

On init, ViewModel calls `loadDashboard()` which:

```kotlin
repository.getUserProfile()
repository.getAccount()
repository.getDashboardSummary(month, year)
repository.getRecentTransactions(limit = 5)
```

Also observes `DataRefreshBus` to reload after transactions change elsewhere.

#### Step 3 — Repository interface (contract)

**File:** `domain/repository/FinanceRepository.kt`

ViewModels depend on this **interface**, not Retrofit directly. That makes mocking easy.

#### Step 4 — API repository implementation

**File:** `data/repository/ApiFinanceRepository.kt`

Example for account balance:

```kotlin
override suspend fun getAccount(): Result<AccountInfo> =
    safeApiCall { accountApi.getAccount() }.mapSuccess { it.toDomain() }
```

#### Step 5 — safeApiCall unwraps envelope

**File:** `data/remote/envelope/safeApiCall.kt`

- Calls the Retrofit suspend function
- Checks `statusCode` in `ApiEnvelope`
- Returns `Result.Success(data)` or `Result.Error(...)`
- Catches `IOException` → network error message

#### Step 6 — Retrofit API service

**File:** `data/remote/api/AccountApiService.kt`

```kotlin
@GET("account/me")
suspend fun getAccount(): ApiEnvelope<AccountDto>
```

Retrofit combines:

- `ApiConfig.BASE_URL` + `"account/me"`
- → `GET https://sansom-saving-api.onrender.com/api/account/me`

#### Step 7 — OkHttp adds auth

**File:** `data/remote/interceptor/AuthInterceptor.kt`

Adds header for protected routes:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

#### Step 8 — Gson parses JSON → DTO

**File:** `data/remote/dto/finance/FinanceDtos.kt`

Example:

```kotlin
data class AccountDto(
    val id: String,
    val accountNumber: String,
    val balance: String  // API sends money as string
)
```

**File:** `data/remote/GsonProvider.kt` — handles `Instant`, `LocalDate` if present in JSON.

#### Step 9 — Mapper converts DTO → domain

**File:** `data/remote/mapper/FinanceMappers.kt`

```kotlin
fun AccountDto.toDomain() = AccountInfo(
    id = id,
    accountNumber = accountNumber,
    balance = money(balance)  // String → BigDecimal
)
```

**File:** `domain/model/FinanceModels.kt` — `AccountInfo` used by UI logic.

#### Step 10 — ViewModel merges results into State

**File:** `presentation/dashboard/DashboardContract.kt`

```kotlin
data class DashboardState(
    val isLoading: Boolean = true,
    val balance: BigDecimal = BigDecimal.ZERO,
    val summary: DashboardSummary? = null,
    val recent: List<RecentTransaction> = emptyList(),
    val error: String? = null,
    ...
)
```

ViewModel:

```kotlin
setState {
    copy(
        isLoading = false,
        balance = accountResult.data.balance,
        summary = summaryResult.data,
        recent = recentResult.data,
        ...
    )
}
```

#### Step 11 — UI displays data

**File:** `presentation/dashboard/DashboardScreen.kt`

- `BalanceHeroCard(balance = MoneyFormatter.format(state.balance), ...)`
- Recent transactions list
- `PeriodSelector` for month navigation

**File:** `ui/util/MoneyFormatter.kt` — formats currency for display.

### 6.3 Write flow example (add expense)

Same layers, reverse direction for mutations:

```
TransactionAddScreen
    → TransactionAddIntent.Save
    → TransactionAddViewModel.save()
    → FinanceRepository.createTransaction(...)
    → TransactionApiService POST transactions
    → safeApiCall
    → DataRefreshBus.notifyChanged()
    → DashboardViewModel reloads (silent)
    → Home balance updates
```

---

## 7. Quick Reference: Important Files

### Configuration


| File                               | Purpose                |
| ---------------------------------- | ---------------------- |
| `gradle/libs.versions.toml`        | Library versions       |
| `app/build.gradle.kts`             | Dependencies           |
| `data/remote/ApiConfig.kt`         | Backend URL            |
| `data/mock/MockUiConfig.kt`        | Mock vs real API       |
| `app/src/main/AndroidManifest.xml` | Permissions & services |


### Networking stack


| File                                   | Purpose                      |
| -------------------------------------- | ---------------------------- |
| `data/remote/RetrofitClient.kt`        | Retrofit + OkHttp builder    |
| `data/remote/envelope/ApiEnvelope.kt`  | Response wrapper             |
| `data/remote/envelope/safeApiCall.kt`  | Safe API execution           |
| `data/remote/api/*.kt`                 | Endpoint interfaces          |
| `data/remote/dto/**/*.kt`              | Request/response JSON models |
| `data/remote/mapper/FinanceMappers.kt` | DTO → domain                 |


### Auth & session


| File                                         | Purpose               |
| -------------------------------------------- | --------------------- |
| `data/local/TokenStore.kt`                   | Save/read JWT         |
| `data/repository/AuthRepository.kt`          | Login/logout/register |
| `data/remote/interceptor/AuthInterceptor.kt` | Bearer token header   |
| `navigation/AppNavigation.kt`                | Auth gate             |


### DI & app entry


| File                        | Purpose               |
| --------------------------- | --------------------- |
| `SonamSavingApplication.kt` | Init ServiceLocator   |
| `di/ServiceLocator.kt`      | Provides repositories |
| `MainActivity.kt`           | Compose entry point   |


### UI pattern (per feature)


| File pattern    | Purpose                              |
| --------------- | ------------------------------------ |
| `*Screen.kt`    | Compose UI                           |
| `*ViewModel.kt` | State + intents                      |
| `*Contract.kt`  | State/Intent/Effect types (optional) |


---

## Appendix A — Backend API base URL

**Production:** `https://sansom-saving-api.onrender.com/api/`

**Swagger/docs:** Ask backend team for OpenAPI JSON or `/docs` URL.

**Note:** Render free tier may **cold start** (~30–50 seconds idle). First request after sleep can be slow; app timeout is 60 seconds in `RetrofitClient.kt`.

---

## Appendix B — Learning path for beginners

1. Read `MainActivity.kt` → `AppNavigation.kt` → `MainNavigation.kt` (how app opens).
2. Open `DashboardScreen.kt` + `DashboardViewModel.kt` (UI + state).
3. Trace one call: `getAccount()` in `ApiFinanceRepository.kt`.
4. Read `safeApiCall.kt` and `ApiEnvelope.kt` (how errors work).
5. Change `MockUiConfig.USE_MOCK_DATA = true` and compare behavior without network.
6. Add a small feature using the checklist in [Section 4.4](#44-add-a-new-api-endpoint-checklist).

---

## Appendix C — Common issues


| Problem                           | Likely cause                                           | Fix                                      |
| --------------------------------- | ------------------------------------------------------ | ---------------------------------------- |
| Network error to `127.0.0.1:3000` | Local URL without `adb reverse`                        | Use deployed HTTPS URL in `ApiConfig.kt` |
| 401 on all requests               | Token expired / not saved                              | Log in again; check `TokenStore`         |
| Push not received                 | Missing `google-services.json` or token not registered | Verify Firebase + login flow             |
| Balance not updating after add    | Old bug (fixed)                                        | `DataRefreshBus` reloads dashboard       |
| Slow first API call               | Render cold start                                      | Wait or retry; upgrade Render plan       |


---

*Document version: 2026-06-17 — matches codebase with deployed API on Render.*