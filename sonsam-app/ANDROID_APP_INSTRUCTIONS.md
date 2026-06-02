# Sonsam Saving — Android App Implementation Instructions

> **Purpose of this document**
> This is a complete, self-contained instruction set for an AI agent to implement the
> **Sonsam Saving Android app** that consumes the **Sonsam Saving REST API** (NestJS).
> It describes the API contract exactly (auth flow, endpoints, request/response shapes,
> error format) and prescribes how to wire it into an **MVI** Android architecture.
>
> The reader is expected to **already have an Android project scaffolded with an MVI
> structure**. This document tells you what to build *inside* that structure — it does not
> dictate package names. Adapt the package paths to the existing project layout.

---

## 0. Assumed Android tech stack

This plan assumes a modern Android stack. If the existing project differs, keep the
**concepts** (MVI Intent → ViewModel → State, Repository, mappers, token store) and adapt
the libraries.

| Concern | Library |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVI (Intent → ViewModel → State, unidirectional) |
| DI | Hilt |
| Networking | Retrofit + OkHttp + kotlinx-serialization (or Moshi) |
| Async | Coroutines + Flow |
| Token storage | DataStore (Preferences) — encrypted preferred |
| Navigation | Navigation-Compose |
| Image (QR) | Decode Base64 → `Bitmap` (no network image lib needed) |

> **Money/decimal rule:** the API returns all monetary values as **strings** (e.g.
> `"730.00"`). On Android, parse them into `java.math.BigDecimal`, never `Double`/`Float`.
> Likewise, all entity IDs are returned as **strings** (server uses BigInt). Treat IDs as
> `String` end-to-end; do not convert to `Int`/`Long`.

---

## 1. API connection basics

### Base URL

The API uses a global prefix `/api` and listens on the port from `PORT` (defaults to `808`).

- **Android emulator → host machine:** `http://10.0.2.2:808/api/`
- **Physical device on same LAN:** `http://<your-computer-LAN-IP>:808/api/`
- **Production:** `https://<your-domain>/api/`

Put the base URL in `BuildConfig` (per build variant: `debug`/`release`) so it is not
hard-coded.

> Interactive API docs (Swagger) are served at `http://<host>:808/docs` — use it to
> manually verify requests while developing.

### Authentication

- Auth scheme: **JWT Bearer token**.
- Obtain a token from `POST /auth/login` or `POST /auth/verify-email`.
- Send it on every protected request as a header:
  `Authorization: Bearer <token>`
- Token lifetime: **7 days**. There is **no refresh-token endpoint**. When the token
  expires the API returns **401**; the app must route the user back to the login screen.
- `POST /auth/logout` is stateless (server does nothing); on the client, just **delete the
  stored token** and clear in-memory user state.

---

## 2. The universal response envelope

**Every successful response** is wrapped in this envelope:

```json
{
  "statusCode": 200,
  "message": "Login successful",
  "data": { /* endpoint-specific payload, or null */ }
}
```

**Every error** uses this envelope (note the extra `error` field, and `message` may be a
**string OR an array of strings** — validation errors come back as arrays):

```json
{
  "statusCode": 400,
  "message": ["email must be an email", "password must be longer..."],
  "data": null,
  "error": "Bad Request"
}
```

### Implementation requirement

Create generic wrappers and a single place to unwrap them:

```kotlin
@Serializable
data class ApiEnvelope<T>(
    val statusCode: Int,
    // message can be a String or a List<String>; deserialize defensively.
    val message: JsonElement? = null,
    val data: T? = null,
    val error: String? = null,
)
```

- Implement a `safeApiCall { }` helper that:
  1. Runs the Retrofit call.
  2. On HTTP 2xx → returns `envelope.data` as `Result.Success`.
  3. On HTTP error → parses the error body into the envelope, flattens `message`
     (join array with `\n`), and returns `Result.Error(statusCode, message, error)`.
  4. On `IOException` → `Result.Error(network)`.
- Map **401** specially to a `Result.Unauthorized` (or an app-wide event) so the UI layer
  can force-logout and navigate to login.

> **Tip:** A Retrofit `Converter` or an OkHttp `Interceptor` can unwrap the envelope, but a
> `safeApiCall` wrapper in the repository layer is simplest and keeps DTOs clean.

### Pagination payload

Paginated endpoints (`GET /transactions`, `GET /notifications`) put this object in `data`:

```json
{
  "items": [ /* array of items */ ],
  "pagination": { "page": 1, "limit": 20, "total": 45 }
}
```

---

## 3. Cross-cutting client conventions

- **Auth header injection:** add an OkHttp `Interceptor` that reads the token from
  DataStore and attaches `Authorization: Bearer <token>` to every request **except** the
  public auth endpoints (register, verify-email, resend-verification, login,
  forgot-password, reset-password).
- **401 handling:** add an `Authenticator` or response interceptor that, on 401, clears the
  token and emits a global "session expired" event the root navigator observes.
- **Logging:** add `HttpLoggingInterceptor` in debug builds only.
- **Date handling:** transaction `date` is a plain calendar date string `YYYY-MM-DD`.
  Timestamps like `createdAt` are ISO-8601 UTC (`2026-05-10T14:00:00.000Z`). Parse the
  former as `LocalDate`, the latter as `Instant`/`OffsetDateTime`.
- **Enums:** `type` ∈ {`income`, `expense`}; `source` ∈ {`manual`, `transfer`};
  transfer `direction` ∈ {`sent`, `received`}. Define matching Kotlin enums with
  serialized names exactly equal to the lowercase API values.

---

## 4. Complete API endpoint catalog

> All paths below are **relative to the base URL** (which already ends in `/api`).
> 🔓 = public (no token). 🔒 = requires `Authorization: Bearer`.

### 4.1 Auth

#### 🔓 `POST /auth/register` — start registration (sends email OTP)
Request:
```json
{ "fullName": "John Doe", "email": "john@example.com", "password": "securepass123", "phone": "012345678" }
```
- `password` min length **8**. `phone` optional.
- Does **not** create the user yet — it stores a pending registration and emails a 6-digit
  code (valid 10 min).

Response `201` `data`:
```json
{ "email": "john@example.com", "message": "Verification code sent to your email. Code expires in 10 minutes." }
```
Common errors: `400 "Email already registered"`.

#### 🔓 `POST /auth/verify-email` — confirm OTP, create account, return token
Request:
```json
{ "email": "john@example.com", "code": "482913" }
```
- `code` must be exactly 6 digits.

Response `200` `data` (**this logs the user in**):
```json
{
  "token": "eyJhbGci...",
  "user": { "id": "1", "fullName": "John Doe", "email": "john@example.com" },
  "account": { "accountNumber": "ACC-20260429-00001", "balance": "0.00" }
}
```
On success: store token, store user, navigate to the authenticated graph.

#### 🔓 `POST /auth/resend-verification`
Request: `{ "email": "john@example.com" }` → Response `200`, `data: null`.
(Silently no-ops if there is no pending registration. Respect the 60s resend cooldown — a
too-soon resend returns `429`.)

#### 🔓 `POST /auth/login`
Request: `{ "email": "john@example.com", "password": "securepass123" }`
Response `200` `data`:
```json
{ "token": "eyJhbGci...", "user": { "id": "1", "fullName": "John Doe", "email": "john@example.com" } }
```
Error: `401 "Invalid email or password"`.

#### 🔓 `POST /auth/forgot-password`
Request: `{ "email": "john@example.com" }` → `200`, `data: null`.
(Always returns success even if the email is unknown — do not leak account existence.)

#### 🔓 `POST /auth/reset-password`
Request:
```json
{ "email": "john@example.com", "code": "482913", "newPassword": "newsecurepass123" }
```
- `code` 6 digits; `newPassword` min 8. → `200`, `data: null`.

#### 🔒 `POST /auth/logout`
No body. → `200`, `data: null`. Client deletes the token.

---

### 4.2 User — `🔒`

#### `GET /users/me`
Response `data`:
```json
{ "id": "1", "fullName": "John Doe", "email": "john@example.com", "phone": "012345678", "createdAt": "2026-04-29T04:43:29.250Z" }
```
(`phone` may be `null`.)

#### `PUT /users/me`
Request (both optional): `{ "fullName": "John Updated", "phone": "098765432" }` → `200`, `data: null`.
After success, re-fetch `GET /users/me` (the update endpoint returns no body).

---

### 4.3 Account — `🔒`

#### `GET /account/me`
```json
{ "accountNumber": "ACC-20260429-00001", "balance": "0.00", "createdAt": "2026-04-29T04:43:29.568Z" }
```

#### `GET /account/qr`
```json
{ "accountNumber": "ACC-20260429-00001", "ownerName": "John Doe", "qrImageBase64": "data:image/png;base64,iVBORw0K..." }
```
- `qrImageBase64` is a **data URL**. Strip the `data:image/png;base64,` prefix, then
  `Base64.decode(...)` → `BitmapFactory.decodeByteArray(...)` to display.

---

### 4.4 Category — `🔒`

| Method | Path | Body | Response data |
|---|---|---|---|
| GET | `/categories?type=income\|expense` | — | `[ { id, name, type, createdAt } ]` |
| POST | `/categories` | `{ "name": "Freelance", "type": "income" }` | `{ id, name, type, createdAt }` (201) |
| PUT | `/categories/:id` | `{ "name": "Side Hustle" }` | `null` |
| DELETE | `/categories/:id` | — | `null` (soft delete) |

Business rules to surface in UI:
- A new user automatically gets **12 default categories** (5 income, 7 expense).
- Categories named **`Transfer In`** and **`Transfer Out`** are protected: editing/deleting
  returns `403` — hide edit/delete affordances for them.
- `type` cannot be changed after creation (no field for it on update).

---

### 4.5 Transaction — `🔒`

#### `GET /transactions` (paginated, newest first)
Query params (all optional): `type`, `source`, `categoryId`, `start` (YYYY-MM-DD),
`end` (YYYY-MM-DD), `page` (default 1), `limit` (default 20, max 100).
Response `data` = pagination payload whose `items` are:
```json
{
  "id": "1",
  "amount": "15.50",
  "type": "expense",
  "source": "manual",
  "category": { "id": "7", "name": "Food" },
  "date": "2026-05-03",
  "note": "Lunch",
  "refId": null,
  "createdAt": "2026-05-03T12:30:00.000Z"
}
```
(`refId` is the Transfer id when `source = "transfer"`, otherwise `null`.)

#### `GET /transactions/:id`
Returns a single object with the same shape as the list item above.

#### `POST /transactions` — create manual transaction
Request:
```json
{ "amount": 500.0, "type": "income", "categoryId": 1, "date": "2026-05-01", "note": "Monthly salary" }
```
- `amount` positive, max 2 decimals. `note` optional, max 500 chars.
- `categoryId` must belong to the user **and** its `type` must match the transaction `type`.
- Creating an **expense larger than the current balance → `400`** (no overdraft).

Response `201` `data`:
```json
{ "id": "10", "amount": "500.00", "type": "income", "source": "manual", "newBalance": "750.00" }
```
Use `newBalance` to update local account state without re-fetching.

#### `PUT /transactions/:id`
Request (all optional, but send at least one): `{ amount?, categoryId?, date?, note? }`.
`type` and `source` are **not** editable. → `200`, `data: null`.
Transactions with `source = "transfer"` are **immutable → `403`**.

#### `DELETE /transactions/:id`
Reverses the balance effect. → `200`, `data: null`.
Transfer-sourced transactions → `403`.

---

### 4.6 Transfer — `🔒`

#### `POST /transfer` — send money (P2P)
Request:
```json
{ "receiverAccountNumber": "ACC-20260429-00002", "amount": 20.0, "note": "Treat for coffee" }
```
- `receiverAccountNumber` must match regex `ACC-\d{8}-\d{5}`.
- Cannot transfer to your own account → `400`. Unknown receiver → `404`.
  Insufficient balance → `400`.

Response `200` `data`:
```json
{
  "transferId": "5",
  "amount": "20.00",
  "receiver": { "accountNumber": "ACC-20260429-00002", "name": "Jane Doe" },
  "newBalance": "230.00"
}
```
A transfer atomically creates: 1 transfer row, 2 transactions (sender expense / receiver
income, both `source=transfer`), and a notification for the receiver.

#### `GET /transfer/history`
Query (optional): `direction=sent|received`, `start`, `end`.
Response `data` (array, newest first):
```json
[
  {
    "transferId": "5",
    "direction": "sent",
    "amount": "20.00",
    "note": "Treat for coffee",
    "counterpart": { "name": "Jane Doe", "accountNumber": "ACC-20260429-00002" },
    "createdAt": "2026-05-10T14:00:00.000Z"
  }
]
```
`direction` = `sent` when the current user sent it, `received` when they received it.

---

### 4.7 Notification — `🔒`

#### `GET /notifications` (paginated)
Query (optional): `isRead` (true/false), `page`, `limit`.
`items`:
```json
{ "id": "1", "title": "Transfer Received", "message": "You received 20.00 from John Doe", "isRead": false, "createdAt": "2026-05-10T14:00:00.000Z" }
```

#### `PUT /notifications/read-all` → mark all read. `200`, `data: null`.
#### `PUT /notifications/:id/read` → mark one read. `200`, `data: null`.

#### `POST /notifications/settings` — upsert preferences
Request:
```json
{ "transferAlert": true, "monthlyReport": true, "lowBalanceAlert": true, "lowBalanceThreshold": 50 }
```
- `lowBalanceThreshold` positive number, max 2 decimals.

Response `data`:
```json
{ "transferAlert": true, "monthlyReport": true, "lowBalanceAlert": true, "lowBalanceThreshold": "50.00" }
```
> Note: there is **no GET** for settings in the current API — the app cannot read existing
> settings back. Treat the settings screen as write-only for now (or cache the last-saved
> values locally). Flag this to the backend team if a read is needed.

---

### 4.8 Dashboard — `🔒`

#### `GET /dashboard/summary`
Query (optional, both-or-neither): `month` (1–12), `year`. Omit both = all-time.
```json
{ "totalBalance": "730.00", "totalIncome": "1000.00", "totalExpense": "270.00", "period": "May 2026" }
```
`totalBalance` is the live account balance (not period-scoped). `period` is `"All time"`
when no month/year given.

#### `GET /dashboard/recent`
Query (optional): `limit` (default 10, max 100).
```json
[ { "id": "10", "amount": "15.50", "type": "expense", "source": "manual", "category": "Food", "date": "2026-05-03", "note": "Lunch" } ]
```
(Note: here `category` is a **plain string**, unlike `/transactions` where it is an object.)

---

### 4.9 Reports — `🔒`

#### `GET /reports/monthly?month=5&year=2026` (both required)
```json
{ "month": "May 2026", "totalIncome": "1000.00", "totalExpense": "270.00", "netSavings": "730.00" }
```

#### `GET /reports/category?type=expense&month=5&year=2026`
`type` required; `month`/`year` optional (both-or-neither).
```json
{
  "type": "expense",
  "period": "May 2026",
  "grandTotal": "270.00",
  "breakdown": [ { "category": "Food", "total": "120.00", "count": 8, "percentage": 44.4 } ]
}
```
Sorted by `total` descending. Good for a pie/donut chart.

#### `GET /reports/trends?months=6` (optional, default 6, max 24)
```json
[ { "month": "May 2026", "income": "1000.00", "expense": "270.00", "savings": "730.00" } ]
```
Chronological order. Good for a line/bar chart.

#### `GET /reports/weekly?month=5&year=2026` (both required)
```json
[ { "week": "Week 1", "startDate": "2026-05-01", "endDate": "2026-05-07", "income": "500.00", "expense": "300.00", "savings": "200.00" } ]
```
Returns 4 or 5 weekly buckets for the month.

---

## 5. Suggested data-layer structure (adapt to your MVI project)

```
data/
  remote/
    api/
      AuthApi.kt            // Retrofit interfaces, one per resource
      UserApi.kt
      AccountApi.kt
      CategoryApi.kt
      TransactionApi.kt
      TransferApi.kt
      NotificationApi.kt
      DashboardApi.kt
      ReportApi.kt
    dto/                    // @Serializable request/response DTOs (mirror section 4)
    envelope/
      ApiEnvelope.kt
      safeApiCall.kt
    interceptor/
      AuthInterceptor.kt    // attaches Bearer token
      TokenAuthenticator.kt // handles 401 → logout
  local/
    TokenStore.kt           // DataStore: save/read/clear token + user summary
  mapper/                   // DTO -> domain model mappers
  repository/
    AuthRepository.kt
    UserRepository.kt
    AccountRepository.kt
    CategoryRepository.kt
    TransactionRepository.kt
    TransferRepository.kt
    NotificationRepository.kt
    DashboardRepository.kt
    ReportRepository.kt
domain/
  model/                    // clean Kotlin models (BigDecimal money, LocalDate dates)
  usecase/                  // optional: one use case per action
di/
  NetworkModule.kt          // Retrofit, OkHttp, interceptors, converters
  RepositoryModule.kt
```

- **Repositories return** `Result<DomainModel>` (your sealed result type), never raw DTOs.
- **Mappers** convert DTO strings → `BigDecimal`/`LocalDate`/enums at the data boundary so
  the rest of the app deals only with clean types.

---

## 6. MVI wiring (per feature)

For **each feature/screen**, follow the standard MVI triad. Example for Login:

```kotlin
// 1. State — everything the screen renders
data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

// 2. Intent — everything the user can do
sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
}

// 3. Effect — one-shot events (navigation, snackbars)
sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data class ShowError(val message: String) : LoginEffect
}
```

The `ViewModel` exposes `StateFlow<LoginState>` + `Channel/SharedFlow<LoginEffect>`,
receives `onIntent(intent)`, calls the repository, and reduces results into new state.
Replicate this pattern for every screen below.

---

## 7. Screen → endpoint map (build order)

Implement in this order; each phase is shippable on its own.

### Phase 1 — Auth & session foundation
- **Network/DI setup**, `TokenStore`, envelope + `safeApiCall`, `AuthInterceptor`,
  401 → logout plumbing.
- **Screens:** Login, Register, Verify-Email (OTP entry + resend), Forgot-Password,
  Reset-Password.
- **Endpoints:** all of `4.1`.
- **Session bootstrap:** on app start, if a token exists in DataStore, go to Home; else Login.

### Phase 2 — Home / Dashboard
- **Screens:** Home (balance card + summary + recent transactions).
- **Endpoints:** `GET /account/me`, `GET /dashboard/summary`, `GET /dashboard/recent`.

### Phase 3 — Transactions
- **Screens:** Transaction list (filters + pagination/infinite scroll), Transaction detail,
  Add/Edit transaction (category picker driven by `GET /categories?type=`).
- **Endpoints:** all of `4.5` + `GET /categories`.
- Reflect `newBalance` from create into the dashboard/account state.

### Phase 4 — Transfer
- **Screens:** Send money (enter/scan account number, amount, note), Transfer history.
- **Endpoints:** all of `4.6`.
- Optional: scan the receiver's QR (the payload is just the account number string).

### Phase 5 — Categories management
- **Screens:** Category list, create, rename, delete (respect protected `Transfer In/Out`).
- **Endpoints:** all of `4.4`.

### Phase 6 — Notifications
- **Screens:** Notification list (mark one / mark all read), Notification settings.
- **Endpoints:** all of `4.7`.

### Phase 7 — Reports & Profile
- **Screens:** Reports (monthly, category breakdown chart, trends chart, weekly), Account QR,
  Profile (view/edit), Logout.
- **Endpoints:** all of `4.9`, `GET /account/qr`, `GET/PUT /users/me`, `POST /auth/logout`.

---

## 8. Error-handling UX rules

- **Validation errors (`400` with `message` array):** show the joined messages; if a screen
  has per-field validation, prefer client-side validation that mirrors the API rules:
  - password ≥ 8 chars; OTP code exactly 6 digits; amount > 0 with ≤ 2 decimals;
    receiver account number matches `ACC-\d{8}-\d{5}`.
- **`401`:** clear token, navigate to Login, optionally toast "Session expired".
- **`403`:** show "This action isn't allowed" (e.g. editing a transfer transaction or a
  protected category).
- **`404`:** "Not found" (e.g. unknown receiver account / deleted record).
- **`409`:** conflict (e.g. duplicate email) — show the server `message`.
- **`429`:** too many requests (OTP resend cooldown) — show the server `message` (it includes
  the seconds to wait) and disable the resend button on a countdown.
- **Network/`IOException`:** "No internet connection. Please try again."
- **`500`:** generic "Something went wrong."

---

## 9. Acceptance checklist (definition of done)

- [ ] App reads base URL from `BuildConfig`; emulator points at `10.0.2.2:808/api`.
- [ ] Token persists across app restarts (DataStore); auto-login when a valid token exists.
- [ ] Every protected request carries `Authorization: Bearer`; auth endpoints do not.
- [ ] 401 anywhere forces logout + navigation to Login.
- [ ] Register → receive email OTP → verify → land authenticated with account created.
- [ ] Login/logout round-trip works; logout clears token and state.
- [ ] Forgot/reset password flow works end-to-end.
- [ ] Dashboard shows live balance + period summary + recent transactions.
- [ ] Create income increases balance; create over-budget expense is blocked with a clear message.
- [ ] Transaction list filters (type/source/category/date) + pagination work.
- [ ] Transfer succeeds, updates balance, appears in history; self/unknown/insufficient errors handled.
- [ ] Categories: defaults visible; create/rename/delete work; `Transfer In/Out` are protected in UI.
- [ ] Notifications list + mark read/all-read; settings can be saved.
- [ ] Reports: monthly, category breakdown, trends, weekly all render (charts optional but encouraged).
- [ ] All money parsed as `BigDecimal`; all IDs handled as `String`.
- [ ] All API access goes through repositories returning a sealed `Result`; no DTOs leak into UI.

---

## 10. Quick reference — endpoint table

| # | Method | Path | Auth | Body / Query | Returns |
|---|---|---|---|---|---|
| 1 | POST | `/auth/register` | 🔓 | fullName,email,password,phone? | {email,message} |
| 2 | POST | `/auth/verify-email` | 🔓 | email,code | {token,user,account} |
| 3 | POST | `/auth/resend-verification` | 🔓 | email | null |
| 4 | POST | `/auth/login` | 🔓 | email,password | {token,user} |
| 5 | POST | `/auth/forgot-password` | 🔓 | email | null |
| 6 | POST | `/auth/reset-password` | 🔓 | email,code,newPassword | null |
| 7 | POST | `/auth/logout` | 🔒 | — | null |
| 8 | GET | `/users/me` | 🔒 | — | {id,fullName,email,phone,createdAt} |
| 9 | PUT | `/users/me` | 🔒 | fullName?,phone? | null |
| 10 | GET | `/account/me` | 🔒 | — | {accountNumber,balance,createdAt} |
| 11 | GET | `/account/qr` | 🔒 | — | {accountNumber,ownerName,qrImageBase64} |
| 12 | GET | `/categories` | 🔒 | ?type | [{id,name,type,createdAt}] |
| 13 | POST | `/categories` | 🔒 | name,type | {id,name,type,createdAt} |
| 14 | PUT | `/categories/:id` | 🔒 | name | null |
| 15 | DELETE | `/categories/:id` | 🔒 | — | null |
| 16 | GET | `/transactions` | 🔒 | ?type,source,categoryId,start,end,page,limit | {items[],pagination} |
| 17 | GET | `/transactions/:id` | 🔒 | — | TransactionResponse |
| 18 | POST | `/transactions` | 🔒 | amount,type,categoryId,date,note? | {id,amount,type,source,newBalance} |
| 19 | PUT | `/transactions/:id` | 🔒 | amount?,categoryId?,date?,note? | null |
| 20 | DELETE | `/transactions/:id` | 🔒 | — | null |
| 21 | POST | `/transfer` | 🔒 | receiverAccountNumber,amount,note? | {transferId,amount,receiver,newBalance} |
| 22 | GET | `/transfer/history` | 🔒 | ?direction,start,end | [TransferHistoryItem] |
| 23 | GET | `/notifications` | 🔒 | ?isRead,page,limit | {items[],pagination} |
| 24 | PUT | `/notifications/read-all` | 🔒 | — | null |
| 25 | PUT | `/notifications/:id/read` | 🔒 | — | null |
| 26 | POST | `/notifications/settings` | 🔒 | transferAlert,monthlyReport,lowBalanceAlert,lowBalanceThreshold | settings |
| 27 | GET | `/dashboard/summary` | 🔒 | ?month,year | {totalBalance,totalIncome,totalExpense,period} |
| 28 | GET | `/dashboard/recent` | 🔒 | ?limit | [RecentTransaction] |
| 29 | GET | `/reports/monthly` | 🔒 | month,year | {month,totalIncome,totalExpense,netSavings} |
| 30 | GET | `/reports/category` | 🔒 | type,month?,year? | {type,period,grandTotal,breakdown[]} |
| 31 | GET | `/reports/trends` | 🔒 | ?months | [TrendItem] |
| 32 | GET | `/reports/weekly` | 🔒 | month,year | [WeeklyItem] |

---

*Generated from the Sonsam Saving NestJS API source (Prisma schema v1.4.0). If the API
changes, update sections 4 and 10 accordingly.*
