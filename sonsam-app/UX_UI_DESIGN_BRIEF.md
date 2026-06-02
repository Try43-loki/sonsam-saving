# Sonsam Saving — UX/UI Design Brief (AI Prompt)

Use this document as a **copy-paste master prompt** for UX/UI tools (Figma AI, Galileo, v0, Uizard, etc.) to design the full Sonsam Saving Android app.

**Related docs:** `ANDROID_APP_INSTRUCTIONS.md` (API contract), existing Compose screens under `app/src/main/java/com/example/sonam_saving/presentation/`.

---

## Master prompt (copy everything below this line into your design AI)

```
# Project: Sonsam Saving — Mobile App UX/UI Design Brief

Design a complete UX/UI system for an Android personal finance / savings app named **Sonsam Saving** (brand may appear as "SANSAM" in mockups). Target: Cambodia-friendly consumer fintech — approachable, trustworthy, modern. Platform: mobile portrait only (Android), 390×844 baseline frame.

---

## DESIGN DIRECTION (required)

Combine TWO styles intentionally:

### 1) SANSAM Fintech Vibe (reference mock)
- Primary: vibrant **royal/sky blue** (not teal) for brand, hero card, bottom navigation
- Background: clean **white** or very light cool gray-blue (#F5F8FC)
- Income amounts: **blue** with "+" prefix
- Expense amounts: **coral/red** with "−" prefix
- **Large corner radius** (20–24dp) on cards and buttons
- **Illustrated / 3D-style category icons** for transactions (wallet, food, car, etc.) — playful but professional
- Bold sans for money and headings (Sora-like); regular sans for body (Inter-like)
- Top bar: hamburger menu | centered logo | notification bell
- Optional: small **Cambodia flag** near user greeting (localization affordance)
- Bottom nav: **solid blue dock** with rounded top; **center white FAB** with blue "+" for add transaction
- Hero balance card: large blue card, white "Total Balance" + huge amount, growth line ("↑ 50% from last month"), **white footer strip** split into Total Income | Total Expense

### 2) Liquid Glass (selective — NOT everywhere)
Apply glass only to **chrome and layers**, NOT to primary money display:
- **Glass:** top app bar, bottom navigation (frosted blur + blue tint), bottom sheets, filter chips bar, optional transaction row frosting
- **Solid:** balance hero card body, all currency amounts, FAB button (opaque white), primary CTAs
- Glass recipe: background blur + white 12–18% overlay + thin white border highlight + soft shadow
- Avoid illegible text on heavy blur; maintain WCAG contrast

**Do NOT** use generic Material gray-only UI or dark mode unless asked.

---

## APP STRUCTURE & NAVIGATION

### Unauthenticated flow (Auth graph)
Linear + branching:
Register → Verify Email → Main app
OR Login → Main app
OR Forgot Password → Login

### Authenticated flow (Main graph)
**Bottom navigation (5 slots):**
1. Home (Dashboard)
2. Transactions (list)
3. **Center FAB** — Add Transaction (not a tab label)
4. Charts (Analytics)
5. More (Settings)

**Stack screens** (open on top, back arrow):
- Transaction Detail
- Add Transaction / Edit Transaction (same layout)
- Categories management
- Transfer (send money + history)
- Notifications inbox
- (From Settings) Profile edit, Account QR full view, Notification settings

**Global:** 401/session expired → return to Login with toast "Session expired"

---

## SCREEN-BY-SCREEN SPECIFICATIONS

Design each screen as a high-fidelity mockup + note empty/loading/error states where listed.

---

### AUTH-1: Login
**Purpose:** Returning user sign-in
**Fields:** Email, Password (show/hide), primary "Login" button
**Links:** Register, Forgot password
**Validation hints:** Email format, password min 8 chars
**States:** Default, loading, inline errors, network error banner
**Style:** Warm welcome copy; same blue + glass header as main app for consistency
**Success:** Navigate to Dashboard

---

### AUTH-2: Register
**Purpose:** Start registration; server emails 6-digit OTP (not instant account)
**Fields:** Full name, Email, Password, Confirm password, Phone (optional)
**CTA:** Register
**Link:** Back to Login
**States:** Validation errors, 409 duplicate email, loading
**Success:** Navigate to Verify Email with email shown

---

### AUTH-3: Verify Email (OTP)
**Purpose:** Enter 6-digit code from email; creates account + logs in
**Shows:** Email being verified, 6-digit OTP input (single row or boxes)
**Actions:** Verify, Resend code (60s cooldown UI), Back to Login
**States:** Wrong code, 429 resend cooldown countdown, loading
**Success:** Navigate to Dashboard (first-time user sees new account)

---

### AUTH-4: Forgot / Reset Password (multi-step, one flow)
**Step 1:** Email → "Send reset code"
**Step 2:** 6-digit code
**Step 3:** New password + Confirm password → Submit
**Always:** Back navigation between steps
**States:** Same as auth patterns above
**Success:** Navigate to Login

---

### MAIN-1: Dashboard (Home tab) — PRIMARY SCREEN
**Purpose:** Financial overview at a glance
**Header:**
- Top glass bar: menu | SONSAM logo | bell (unread dot optional)
- "Good Morning, {firstName}" + date (e.g. May 01, 2026)
- Optional flag icon (Cambodia)

**Hero card (SOLID blue, not glass):**
- Label: Total Balance
- Amount: $730.00 (large)
- Subcaption: savings rate or "↑ X% from last month" (computed, not from API)
- Bottom white inset row: Total Income (blue, ↑) | Total Expense (red, ↓)

**Quick Actions (two equal tiles):**
- Add Income — light blue tile, up-arrow icon in circle
- Add Expense — light coral tile, down-arrow icon in circle

**Monthly Overview card (optional section):**
- Title: Monthly Overview + period label (e.g. May 2026)
- Two progress bars: Spent (red) vs Saved (green/blue) relative to income

**Recent Transactions (5 items):**
- Section title: Recent Transactions
- Rows: illustrated icon | category name + note | date | signed amount (blue/red)
- Tap row → Transaction Detail

**Bottom:** Glass-blue navigation + center FAB
**States:** Skeleton loading, pull-to-refresh, error with retry
**API mapping (for dev reference):** GET /users/me, /account/me, /dashboard/summary, /dashboard/recent?limit=5

---

### MAIN-2: Transactions List (Transactions tab)
**Purpose:** Browse and filter all transactions, paginated
**Header:** Title "Transactions" + optional filter icon
**Filter chips:** All | Income | Expense (+ advanced: source, category, date range in sheet)
**List rows:** Same visual language as dashboard recent items; show time from createdAt (e.g. 09:00 AM)
**Pagination:** Infinite scroll loader at bottom
**Tap row:** Transaction Detail
**Empty:** "No transactions yet" + CTA Add Transaction
**API:** GET /transactions?type&source&categoryId&start&end&page&limit

---

### MAIN-3: Add Transaction (FAB / from Dashboard quick actions)
**Purpose:** Create manual income or expense
**Entry variants:** FAB (default expense), "Add Income" (prefill income), "Add Expense" (prefill expense)
**Fields:**
- Type toggle: Income | Expense
- Amount (large numeric input or keypad)
- Category grid (icons/emojis from GET /categories?type=)
- Date picker (YYYY-MM-DD)
- Note optional (max 500 chars, counter)
**CTA:** Save
**Sheet style:** Glass bottom sheet or full screen with glass top bar
**Success:** Close + updated balance hint (newBalance from API)
**API:** POST /transactions

---

### MAIN-4: Edit Transaction
**Purpose:** Same layout as Add; prefilled from GET /transactions/:id
**If source = transfer:** Show read-only state + message "Transfer transactions cannot be edited" — hide Save or disable fields
**Actions:** Save (PUT), optional Delete from detail screen instead
**API:** GET /transactions/:id, PUT /transactions/:id

---

### MAIN-5: Transaction Detail
**Purpose:** Read one transaction; edit/delete if allowed
**Content:** Category icon, amount (signed color), type, source, date, note, refId if transfer
**Actions:** Edit (manual only), Delete (confirm dialog; manual only)
**Transfer source:** No edit/delete; explanatory banner
**API:** GET /transactions/:id, DELETE /transactions/:id

---

### MAIN-6: Analytics (Charts tab)
**Purpose:** Reports and trends
**Header:** Month/year selector (default current)
**Sections:**
1. Monthly summary card — income, expense, net savings (GET /reports/monthly)
2. Donut chart — category breakdown; toggle Income / Expense (GET /reports/category)
3. Trends — 6-month bar/line chart income vs expense (GET /reports/trends?months=6)
4. Optional: Weekly bars for selected month (GET /reports/weekly)
**Style:** Charts on white/glass cards; keep amounts readable; blue/red semantics
**Empty:** No data for period

---

### MAIN-7: Settings / More (tab)
**Purpose:** Profile, tools, logout
**Sections:**
- Profile card: avatar placeholder, full name, email, phone — tap to edit
- Account QR preview card (tap → full QR screen)
- Menu rows with chevron: Categories, Send Money (Transfer), Notifications, Notification Settings
- Logout button (destructive, bottom)

**Sub-screens to design:**

#### MAIN-7a: Profile Edit
Fields: Full name, Phone — Save
API: GET /users/me, PUT /users/me

#### MAIN-7b: Account QR (full)
Large QR image (from base64 data URL), account number, owner name, Share/Save optional
API: GET /account/qr

#### MAIN-7c: Notification Settings
Toggles: Transfer alert, Monthly report, Low balance alert
Field: Low balance threshold amount
Note: API is write-only (POST) — no load from server; show last-saved or defaults
CTA: Save settings
API: POST /notifications/settings

---

### MAIN-8: Categories Management
**Purpose:** CRUD user categories
**Layout:** Grid of category tiles (emoji/icon + name + type badge)
**Actions:** Add category (name + type income/expense), Rename, Delete
**Protected:** "Transfer In" and "Transfer Out" — no edit/delete icons (system categories)
**Defaults:** New users have 12 default categories — show in grid
**API:** GET/POST/PUT/DELETE /categories

---

### MAIN-9: Transfer (Send Money)
**Purpose:** P2P transfer via account number
**Tab or sections:**
1. **Send** — Receiver account (ACC-YYYYMMDD-#####), amount, note; Scan QR button (fills account number); Send CTA
2. **History** — list: direction sent/received, counterpart name, amount, date
**Validation UI:** Invalid account format, insufficient balance, self-transfer, receiver not found
**Success:** Show new balance + success snackbar
**API:** POST /transfer, GET /transfer/history

---

### MAIN-10: QR Scanner (modal)
**Purpose:** Scan receiver account QR for transfer
**UI:** Camera viewfinder, corner brackets, cancel, permission denied state
**Result:** Return account number string to Transfer screen
**Note:** QR payload is account number only

---

### MAIN-11: Notifications Inbox
**Purpose:** List alerts (transfer received, low balance, monthly report)
**Rows:** Title, message, time, unread indicator
**Actions:** Mark one read, Mark all read (toolbar)
**Pagination:** Optional load more
**API:** GET /notifications, PUT read endpoints

---

## COMPONENTS LIBRARY (design system deliverables)

Provide reusable components:
1. Glass top app bar
2. Glass bottom navigation + FAB
3. Solid hero balance card (blue + white income/expense footer)
4. Quick action tile (income / expense variants)
5. Transaction list row (illustrated icon variant)
6. Amount text (+ blue / − red)
7. Primary / secondary / destructive buttons (16dp radius)
8. Filter chips
9. Category picker grid cell
10. OTP input (6 digit)
11. Progress bar (spent / saved)
12. Chart cards (donut, bar)
13. Settings list row with chevron
14. Empty, loading skeleton, error inline + full screen
15. Confirm dialog (delete transaction)

---

## UX RULES (must follow)

- Money: always 2 decimals, currency prefix (e.g. $), BigDecimal-safe display
- IDs: never shown to user except account number on QR/transfer
- Income = blue +, Expense = red − (consistent app-wide)
- Transfer-sourced transactions: visually distinct (badge "Transfer") and immutable
- Do not invent features: no crypto, no stocks, no chat — only personal savings/transactions/transfers/categories/reports/notifications
- Accessibility: 44dp min touch targets, readable type on glass (≥4.5:1 contrast)

---

## DELIVERABLES REQUESTED FROM AI

1. **Design system page** — colors, type scale, radius, glass vs solid rules, icons style
2. **High-fidelity mockups** for all screens listed (AUTH-1–4, MAIN-1–11)
3. **User flow diagram** — auth + main + FAB + deep links
4. **Interactive prototype** optional — tab bar + FAB + back stack
5. **Handoff notes** for Android Jetpack Compose implementation (spacing in dp, hex colors, font names Sora + Inter)

---

## REFERENCE

- App package: Sonsam Saving, Kotlin + Jetpack Compose, MVI architecture
- API: 32 REST endpoints (NestJS); auth JWT Bearer; envelope { statusCode, message, data }
- Existing code screens map 1:1 to labels above for developer handoff

Generate designs that feel like the SANSAM blue fintech mock upgraded with selective liquid glass — premium, friendly, and clear for money data.
```

---

## Short prompt (character-limited tools)

```
Design Sonsam Saving Android app: blue SANSAM fintech + selective liquid glass (glass nav/sheets only; solid balance card). Screens: Login, Register, OTP Verify, Forgot Password (3 steps), Dashboard (hero balance, quick actions, recent tx), Transaction list+filters, Add/Edit transaction, Transaction detail, Analytics (donut+trends), Settings/More (profile, QR, categories link, transfer link, notifications, logout), Categories grid, Transfer send+history, QR scanner, Notifications inbox. Bottom nav: Home, Trans, FAB+, Charts, More. Illustrated category icons, blue income, red expense, Cambodia-friendly. Deliver design system + all hi-fi screens + flows for Compose handoff.
```

---

## Screen checklist (maps to codebase)

| ID | Screen | Kotlin screen (if exists) |
|----|--------|---------------------------|
| AUTH-1 | Login | `presentation/auth/login/LoginScreen.kt` |
| AUTH-2 | Register | `presentation/auth/register/RegisterScreen.kt` |
| AUTH-3 | Verify Email | `presentation/auth/verify/VerifyEmailScreen.kt` |
| AUTH-4 | Forgot / Reset Password | `presentation/auth/forgot/ForgotPasswordScreen.kt` |
| MAIN-1 | Dashboard | `presentation/dashboard/DashboardScreen.kt` |
| MAIN-2 | Transactions List | `presentation/transaction_list/TransactionListScreen.kt` |
| MAIN-3 | Add Transaction | `presentation/transaction_add/TransactionAddScreen.kt` |
| MAIN-4 | Edit Transaction | Same as Add (edit mode) |
| MAIN-5 | Transaction Detail | `presentation/transaction_detail/TransactionDetailScreen.kt` |
| MAIN-6 | Analytics | `presentation/analytics/AnalyticsScreen.kt` |
| MAIN-7 | Settings / More | `presentation/settings/SettingsScreen.kt` |
| MAIN-7a | Profile Edit | *Design only — wire later* |
| MAIN-7b | Account QR (full) | Partial in `SettingsScreen.kt` |
| MAIN-7c | Notification Settings | *Design only — wire later* |
| MAIN-8 | Categories | `presentation/categories/CategoriesScreen.kt` |
| MAIN-9 | Transfer | `presentation/transfer/TransferScreen.kt` |
| MAIN-10 | QR Scanner | `presentation/qr_scanner/QrScannerScreen.kt` (scaffold) |
| MAIN-11 | Notifications | `presentation/settings/NotificationsScreen.kt` |

**Exclude from design:** `HomeScreen.kt` (legacy), `EmployeesScreen.kt` (demo), unless still needed.

---

## Design tokens (implementation target)

| Token | Value | Usage |
|-------|--------|--------|
| Primary blue | `#2563EB` (adjust to brand) | Hero, nav, logo |
| Page background | `#F5F8FC` or `#FFFFFF` | Screen base |
| Income | Blue + `+` prefix | Amounts |
| Expense | `#DC2626` / coral + `−` prefix | Amounts |
| Glass surface | White @ 12–18% on blur | Nav, sheets |
| Card radius | 20–24dp | Cards, buttons |
| Fonts | Sora (headings/amounts), Inter (body) | Typography |

---

*Last updated for Sonsam Saving Android app — UI preview with mock data; API per `ANDROID_APP_INSTRUCTIONS.md`.*
