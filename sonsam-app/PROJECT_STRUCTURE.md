# Sonsam Saving — Project Structure

> A map of how the Android project is organised, what each layer/folder is responsible for, and where to find (or add) a given piece of code.
>
> **Package root:** `com.example.sonam_saving`
> **Architecture:** MVI (UI ↔ ViewModel) + Repository + manual Dependency Injection (`ServiceLocator`)

---

## 1. Top-Level Layout

```
sonsam-app/
├── app/                         # The Android application module
│   ├── build.gradle.kts         # App module build config & dependencies
│   ├── google-services.json     # Firebase config (FCM)
│   ├── proguard-rules.pro       # Release shrinking/obfuscation rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/sonam_saving/   # ← all Kotlin source (see §3)
│       │   └── res/                              # resources (strings, drawables, themes)
│       ├── test/                # local unit tests (JVM)
│       └── androidTest/         # instrumented tests (device/emulator)
├── build.gradle.kts             # Root build script (plugin declarations)
├── settings.gradle.kts          # Module + repository settings
├── gradle/
│   └── libs.versions.toml       # Version Catalog (single source of dependency versions)
├── gradlew / gradlew.bat        # Gradle wrapper
├── TECHNICAL_REPORT.md          # Formal technical report
├── TECHNICAL_GUIDE.md           # Beginner-friendly code walkthrough
└── PROJECT_STRUCTURE.md         # ← this file
```

---

## 2. Architecture at a Glance

The code is grouped by **technical layer**, and within the presentation layer by **feature**.

```
presentation/  (UI: Compose screens + MVI ViewModels)
      │  observes State  ▲   sends Intent
      ▼                  │
domain/        (contracts: repository interfaces + models)
      │  implemented by
      ▼
data/          (implementations: API, mappers, local storage, mock)
      │  network
      ▼
   Backend REST API (NestJS + Prisma + PostgreSQL)

core/   → shared building blocks (BaseViewModel, Result, events, session)
di/     → ServiceLocator wires everything together
navigation/ → how screens connect
ui/     → theme + reusable Compose components + formatting utils
push/   → Firebase Cloud Messaging service
```

**Golden rule:** dependencies point *inward*. `presentation` depends on `domain`; `data` implements `domain`. The UI never talks to Retrofit directly — it always goes through a repository interface.

---

## 3. Source Tree (by package)

```
com.example.sonam_saving/
├── MainActivity.kt                 # Single Activity; hosts the Compose UI
├── SonamSavingApplication.kt       # Application class; initialises ServiceLocator + FCM channel
│
├── core/                           # Cross-cutting building blocks (no feature logic)
│   ├── base/BaseViewModel.kt       # Generic MVI base: State + Intent + Effect plumbing
│   ├── event/DataRefreshBus.kt     # App-wide "data changed" signal for silent refresh
│   ├── result/Result.kt            # Sealed result type: Success / Error / Unauthorized / Loading
│   └── session/SessionManager.kt   # Emits "session expired" (401) events to the app
│
├── di/
│   └── ServiceLocator.kt           # Manual DI container: builds Retrofit, repositories, token store
│
├── data/                           # DATA LAYER — how data is actually obtained/stored
│   ├── local/
│   │   ├── AppPreferences.kt       # Single DataStore instance + preference keys
│   │   └── TokenStore.kt           # Save / read / clear the JWT access token
│   ├── mock/                       # In-memory data for running the app without a backend
│   │   ├── MockUiConfig.kt         # Flags: USE_MOCK_DATA, SKIP_AUTH_FOR_PREVIEW
│   │   ├── MockData.kt             # Sample users, transactions, QR, reports
│   │   ├── MockAuthRepository.kt   # Fake auth flow
│   │   └── MockFinanceRepository.kt# Fake finance flow (implements FinanceRepository)
│   ├── remote/                     # Networking
│   │   ├── ApiConfig.kt            # BASE_URL of the backend API
│   │   ├── RetrofitClient.kt       # Builds Retrofit + OkHttp + all service interfaces
│   │   ├── GsonProvider.kt         # Gson with custom Instant / LocalDate adapters
│   │   ├── api/                    # Retrofit service interfaces (one per domain)
│   │   │   ├── AuthApiService.kt
│   │   │   ├── UserApiService.kt
│   │   │   ├── AccountApiService.kt
│   │   │   ├── CategoryApiService.kt
│   │   │   ├── TransactionApiService.kt
│   │   │   ├── TransferApiService.kt
│   │   │   ├── DashboardApiService.kt
│   │   │   ├── ReportApiService.kt
│   │   │   ├── NotificationApiService.kt
│   │   │   └── DeviceApiService.kt
│   │   ├── dto/                    # Data Transfer Objects (match the JSON shapes)
│   │   │   ├── auth/AuthDto.kt
│   │   │   ├── finance/FinanceDtos.kt
│   │   │   └── device/DeviceDtos.kt
│   │   ├── envelope/               # Standard API response wrapper
│   │   │   ├── ApiEnvelope.kt      # { statusCode, message, data, error }
│   │   │   └── SafeApiCall.kt      # Turns an envelope into a typed Result + clean errors
│   │   ├── interceptor/
│   │   │   ├── AuthInterceptor.kt  # Adds "Authorization: Bearer <token>" header
│   │   │   └── TokenAuthenticator.kt# Handles 401 → clears session, returns to login
│   │   └── mapper/
│   │       └── FinanceMappers.kt   # DTO → domain-model conversions
│   └── repository/                 # Concrete repository implementations
│       ├── AuthRepository.kt       # Real auth against the API
│       ├── ApiFinanceRepository.kt # Real finance against the API (implements FinanceRepository)
│       ├── PushRepository.kt       # Fetches FCM token, registers/unregisters device
│       └── SavingRepositoryImpl.kt # (legacy scaffolding — see §6)
│
├── domain/                         # DOMAIN LAYER — pure contracts & models (no Android deps)
│   ├── model/
│   │   ├── AuthModel.kt            # Auth domain models
│   │   ├── FinanceModels.kt        # UserProfile, AccountInfo, Transaction, Transfer, reports…
│   │   └── SavingGoal.kt           # (legacy scaffolding — see §6)
│   ├── repository/
│   │   ├── FinanceRepository.kt    # The main contract the UI depends on
│   │   └── SavingRepository.kt     # (legacy scaffolding — see §6)
│   └── usecase/
│       └── GetSavingGoalsUseCase.kt# (legacy scaffolding — see §6)
│
├── navigation/                     # How screens connect
│   ├── AppNavigation.kt            # Top-level: auth flow vs. main app (token-gated)
│   ├── MainNavigation.kt           # Bottom-nav + inner NavHost for main screens
│   └── MainRoutes.kt               # Route name constants
│
├── presentation/                   # PRESENTATION LAYER — grouped by feature (see §4)
│   ├── auth/                       # login / register / verify / forgot
│   ├── dashboard/                  # home: balance, summary, recent
│   ├── transaction_list/           # list + filters
│   ├── transaction_add/            # add / edit a transaction
│   ├── transaction_detail/         # view a single transaction
│   ├── transfer/                   # send money + history
│   ├── analytics/                  # reports & charts
│   ├── categories/                 # manage categories
│   ├── qr/                         # My QR (show your code)
│   ├── qr_scanner/                 # Scan a QR (CameraX + ML Kit)
│   ├── profile/                    # edit profile
│   └── settings/                   # settings, notifications, notification settings
│
├── push/
│   └── SonsamMessagingService.kt   # FirebaseMessagingService: new token + incoming messages
│
└── ui/                             # Design system & helpers
    ├── theme/
    │   ├── Color.kt                # Colour palette
    │   └── Theme.kt                # Material 3 theme setup
    ├── components/                 # Reusable Composables
    │   ├── SonamComponents.kt      # Cards, hero balance, period selector, etc.
    │   ├── GlassComponents.kt      # Glassmorphism-style components
    │   ├── SonamOtpInput.kt        # OTP code input field
    │   └── SonsamBottomBar.kt      # Bottom navigation bar
    └── util/
        ├── MoneyFormatter.kt       # Formats amounts as currency
        └── CategoryIcons.kt        # Maps category names → emoji/icons
```

---

## 4. The Feature Pattern (Presentation Layer)

Every feature folder under `presentation/` follows the same **MVI** shape, so once you learn one, you know them all. A typical feature has up to four kinds of files:

| File | Role |
| --- | --- |
| `XxxScreen.kt` | The Composable UI. Observes `State`, sends `Intent`s. No business logic. |
| `XxxViewModel.kt` | Holds the `State`, handles `Intent`s, calls the repository. |
| `XxxContract.kt` | Defines the `State`, `Intent` (and optional `Effect`) types. *(Some features keep these inside the ViewModel file instead of a separate contract.)* |
| `MockXxxViewModel.kt` | A mock variant used for previews / offline mode (mainly in `auth/`). |

**Example — Dashboard:**

```
presentation/dashboard/
├── DashboardScreen.kt     # UI: balance hero card, summary, recent list
├── DashboardViewModel.kt  # loads dashboard, reacts to DataRefreshBus
└── DashboardContract.kt   # DashboardState + DashboardIntent
```

**Data flow inside a feature:**

```
User taps  ──Intent──▶  ViewModel.handleIntent()
                              │ calls
                              ▼
                       FinanceRepository (interface)
                              │ implemented by ApiFinanceRepository
                              ▼  network → mappers
                       new State  ──observed──▶  Screen recomposes
```

The **auth** feature is the most sub-divided because it has several steps:

```
presentation/auth/
├── AuthScaffold.kt          # Shared visual wrapper for auth screens
├── AuthScreenBindings.kt    # Wires screens to real or mock view models
├── login/                   # LoginScreen + LoginViewModel (+ Mock)
├── register/                # RegisterScreen + RegisterViewModel (+ Mock)
├── verify/                  # VerifyEmailScreen + VerifyEmailViewModel (+ Mock)
└── forgot/                  # ForgotPasswordScreen + ForgotPasswordViewModel (+ Mock)
```

---

## 5. How the Layers Connect (a real request)

Tracing **"open the dashboard"** end-to-end:

1. **UI** — `DashboardScreen` is shown; its `DashboardViewModel` is created.
2. **ViewModel** — in `init`, it calls `repository.getDashboardSummary(...)` and `repository.getAccount()`.
3. **DI** — `repository` is `ServiceLocator.finance`, which is an `ApiFinanceRepository`.
4. **Data** — the repository calls the Retrofit `DashboardApiService` / `AccountApiService` via `RetrofitClient`.
5. **Networking** — `AuthInterceptor` attaches the JWT; OkHttp sends the HTTPS request to `ApiConfig.BASE_URL`.
6. **Response** — JSON arrives as an `ApiEnvelope`; `SafeApiCall` converts it to a `Result`; `FinanceMappers` converts DTOs to domain models.
7. **Back to UI** — the ViewModel updates its `State`; Compose recomposes and the balance appears.
8. **Refresh** — after a transfer/transaction elsewhere, `DataRefreshBus` notifies the dashboard to **silently** reload so the balance stays current.

---

## 6. Legacy / Scaffolding Files

A few files are early scaffolding from project setup and are **not part of the active finance flow**:

- `domain/model/SavingGoal.kt`
- `domain/repository/SavingRepository.kt`
- `domain/usecase/GetSavingGoalsUseCase.kt`
- `data/repository/SavingRepositoryImpl.kt`

They can be kept as a template for future "savings goals" work or removed during cleanup. Everything else listed above is part of the live application.

---

## 7. Where Do I Add…?

| I want to add… | Put it here |
| --- | --- |
| A new screen | `presentation/<feature>/` (Screen + ViewModel [+ Contract]) |
| A new API endpoint | the matching `data/remote/api/*ApiService.kt` (+ DTO + mapper + repo method) |
| A new reusable UI piece | `ui/components/` |
| A new colour / theme tweak | `ui/theme/` |
| A new domain model | `domain/model/` |
| A new app-wide helper | `core/` |
| A new route | `navigation/MainRoutes.kt` + `MainNavigation.kt` |
| A new dependency | `gradle/libs.versions.toml`, then reference it in `app/build.gradle.kts` |

---

## 8. Key Files Cheat-Sheet

| File | Why it matters |
| --- | --- |
| `SonamSavingApplication.kt` | App startup; initialises `ServiceLocator` and the FCM channel |
| `di/ServiceLocator.kt` | The wiring hub — start here to understand how objects are created |
| `domain/repository/FinanceRepository.kt` | The single contract the whole UI depends on |
| `data/repository/ApiFinanceRepository.kt` | Real implementation; where API calls + refresh signals live |
| `data/remote/RetrofitClient.kt` | Where networking is configured |
| `data/remote/envelope/SafeApiCall.kt` | Standard success/error handling + friendly messages |
| `core/base/BaseViewModel.kt` | The MVI foundation every ViewModel extends |
| `core/event/DataRefreshBus.kt` | Keeps balances/lists up to date across screens |
| `navigation/AppNavigation.kt` | Decides auth flow vs. main app based on the stored token |
| `data/mock/MockUiConfig.kt` | Flip flags to run the app on mock data without a backend |
