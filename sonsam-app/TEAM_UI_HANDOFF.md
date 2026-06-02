# Team split: UI team vs API owner

Use this so **UI/UX developers** can redesign the app **without touching the API layer**. The **API owner** wires Retrofit, repositories, and real data later.

**Reference:** `UX_UI_DESIGN_BRIEF.md`, `ANDROID_APP_INSTRUCTIONS.md`, Lovable preview: https://pixel-perfect-clone-56438.lovable.app/

---

## Roles

| Who | Owns | Does not touch |
|-----|------|----------------|
| **UI team** | Look & feel, Compose screens, theme, components, navigation layout, mock-driven ViewModels | `data/remote/`, Retrofit, DTOs, `AuthInterceptor`, `TokenStore` (unless agreed) |
| **API owner (you)** | Repositories (real), API services, mappers, `safeApiCall`, DI/wiring, swapping mock → real in ViewModels | Can change `*Screen.kt` only when integrating; prefer not to redesign UI |

---

## What the UI team **should do**

### 1. Design deliverables (Figma / Lovable — optional before code)
- All screens in `UX_UI_DESIGN_BRIEF.md` (AUTH-1–4, MAIN-1–11)
- Design system: colors, typography (Sora + Inter), radius, glass vs solid rules
- Components: hero card, glass nav, transaction row, buttons, OTP, charts

### 2. Code — **allowed folders only**

```
app/src/main/java/com/example/sonam_saving/
├── ui/                          ← theme, shared components
│   ├── theme/                   Color.kt, Type.kt, Theme.kt, Shapes.kt
│   ├── components/              SonamComponents.kt, new glass components
│   └── util/                    MoneyFormatter, CategoryIcons (display only)
├── presentation/                ← screens + MVI per feature
│   ├── auth/
│   ├── dashboard/
│   ├── transaction_list/
│   ├── transaction_add/
│   ├── transaction_detail/
│   ├── analytics/
│   ├── settings/
│   ├── categories/
│   └── transfer/
└── navigation/                  MainNavigation.kt, MainRoutes.kt, AppNavigation.kt (layout only)

data/mock/                       ← OK to extend sample data for new UI fields
MockUiConfig.kt                  ← keep USE_MOCK_DATA = true while designing
```

### 3. Per-screen pattern (MVI — UI team maintains)

For each feature folder:

| File | UI team edits |
|------|----------------|
| `*Contract.kt` | `State` (what the screen shows), `Intent` (user actions), `Effect` (navigation, snackbar) |
| `*Screen.kt` | **Main work** — Compose layout, styling, previews |
| `*ViewModel.kt` | Only to **read mock data** and map into `State` — use `MockFinanceRepository`, not Retrofit |

**Rule:** `*Screen.kt` must **never** import `retrofit`, `data.remote`, or DTO classes.

### 4. Use mock data only

- Keep `MockUiConfig.USE_MOCK_DATA = true`
- Keep `MockUiConfig.SKIP_AUTH_FOR_PREVIEW = true` for faster home-screen review (or `false` to test auth UI)
- Extend `MockData.kt` / `MockFinanceRepository.kt` if the design needs new fields (e.g. Cambodia flag, new list columns)
- Domain models in `domain/model/FinanceModels.kt` — **coordinate with API owner** before adding fields (must match API later)

### 5. Navigation & flows

- Bottom bar: Home · Trans · FAB (+) · Charts · More
- Wire buttons to `Effect` / callbacks already in `MainNavigation.kt`
- Do not change route **names** in `MainRoutes.kt` without telling API owner

### 6. Visual target

- Align with Lovable: blue SONSAM, selective liquid glass on nav/sheets, solid balance hero
- Income = blue `+`, Expense = red `−`
- Illustrated or emoji category icons via `CategoryIcons.kt`

### 7. States to design in UI

Every main screen should show (even if mock):

- Loading
- Empty
- Error message
- Success content

---

## What the UI team **must NOT do**

| Do not edit | Why |
|-------------|-----|
| `data/remote/**` | Retrofit, API interfaces, DTOs, interceptors — API owner |
| `data/repository/AuthRepository.kt` (real) | Live auth |
| `data/remote/envelope/**` | API envelope parsing |
| `data/local/TokenStore.kt` | Unless API owner approves |
| `ANDROID_APP_INSTRUCTIONS.md` (API sections) | API contract — propose changes to API owner |
| `app/build.gradle.kts` networking deps | API owner |
| Delete `MockFinanceRepository` | Needed until API is wired |

**Optional avoid:** `domain/repository/` interfaces — API owner may add these when connecting API.

---

## Contract between UI and API (how you integrate later)

1. UI team finalizes `*State` in `*Contract.kt` (field names and types).
2. API owner implements `XxxRepository` returning `Result<DomainModel>` matching that state.
3. API owner changes **one line** in ViewModel: `MockFinanceRepository()` → real repository (or constructor injection).
4. ViewModel maps `Result` → `State` (loading/error/success) — API owner usually does this; UI team can do it if they only use `State` fields.

**Example — Dashboard `State` (UI defines):**

```kotlin
data class DashboardState(
    val isLoading: Boolean,
    val firstName: String,
    val balance: BigDecimal,
    val recent: List<RecentTransaction>,
    val error: String?
)
```

API owner ensures `getUserProfile()`, `getAccount()`, `getDashboardSummary()`, `getRecentTransactions()` fill these fields.

---

## If UI needs a new field

1. UI team adds to `State` + mock in `MockData.kt`
2. Opens issue / message to API owner: “Need `user.avatarUrl` from GET /users/me”
3. API owner adds to DTO → domain → repository
4. UI team does **not** add Retrofit calls themselves

---

## Git / PR rules (suggested)

- UI PR title: `ui: dashboard glass hero` — only `ui/`, `presentation/`, `navigation/`, `data/mock/`
- API PR title: `api: transaction repository` — only `data/remote`, `data/repository`, mappers, ViewModel wiring
- No mixed PR with both unless small integration step agreed

---

## Screens checklist (UI team owns Compose)

- [ ] AUTH: Login, Register, Verify OTP, Forgot/Reset
- [ ] Dashboard (MAIN-1)
- [ ] Transactions list (MAIN-2)
- [ ] Add / Edit transaction (MAIN-3/4)
- [ ] Transaction detail (MAIN-5)
- [ ] Analytics (MAIN-6)
- [ ] Settings / More (MAIN-7)
- [ ] Profile edit (MAIN-7a) — create if missing
- [ ] Account QR full (MAIN-7b)
- [ ] Notification settings (MAIN-7c) — create if missing
- [ ] Categories (MAIN-8)
- [ ] Transfer (MAIN-9)
- [ ] QR scanner (MAIN-10)
- [ ] Notifications (MAIN-11)

**Deprecate / do not use:** `presentation/home/HomeScreen.kt`, `employees/`, `transaction_management/` (legacy).

---

## API owner checklist (you)

- [ ] Implement repositories per `ANDROID_APP_INSTRUCTIONS.md`
- [ ] Fix `TokenStore` + `AuthInterceptor` same DataStore
- [ ] `BuildConfig` base URL
- [ ] Set `MockUiConfig.USE_MOCK_DATA = false`
- [ ] Inject real repos into ViewModels
- [ ] Do not rename `MainRoutes` without syncing UI

---

## Quick start for UI developers

```bash
cd sonsam-app
# Open in Android Studio, run app
# MockUiConfig → SKIP_AUTH_FOR_PREVIEW = true → lands on Dashboard
./gradlew installDebug
```

Read `UX_UI_DESIGN_BRIEF.md` for the AI/design spec. Compare running app vs https://pixel-perfect-clone-56438.lovable.app/
