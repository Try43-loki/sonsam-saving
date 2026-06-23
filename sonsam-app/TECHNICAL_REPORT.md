





# SONSAM SAVING

## A Personal Finance & Money-Transfer Mobile Application

### Technical Report

  
**Group / Team Members:** SONSAM SAVING

**Course:**  ITE304-Android App  
**Professor:** Hong Mom  
**Department / Faculty:** COST  
University **:**  The University of Cambodia

**Submission Date:** 23/06/2026  
 **Version:** 1.0



---

## Contents

1. [Introduction](#1-introduction)
  - [Purpose of the Report](#purpose-of-the-report)
  - [1.1 Objective](#11-objective)
  - [1.2 Scope](#12-scope)
2. [Project Overview](#2-project-overview)
  - [2.1 App Concept and Purpose](#21-app-concept-and-purpose)
  - [2.2 Target Audience](#22-target-audience)
3. [Key Features](#3-key-features)
  - [3.1 Income & Expense Tracking](#31-income--expense-tracking)
  - [3.2 Account-to-Account Money Transfer](#32-account-to-account-money-transfer)
  - [3.3 QR Code Scan & Pay](#33-qr-code-scan--pay)
  - [3.4 Interactive Dashboard & UI](#34-interactive-dashboard--ui)
  - [3.5 Analytics & Reporting](#35-analytics--reporting)
  - [3.6 Push Notifications & Smart Alerts](#36-push-notifications--smart-alerts)
4. [Technology Stack](#4-technology-stack)
  - [4.1 Development Tools & Frameworks](#41-development-tools--frameworks)
  - [4.2 Programming Languages Used](#42-programming-languages-used)
  - [4.3 Database & Backend Services](#43-database--backend-services)
  - [4.4 System Design & Architecture](#44-system-design--architecture)
    - [4.4.1 Data Flow Diagram (DFD)](#441-data-flow-diagram-dfd)
    - [4.4.2 Application Flowchart](#442-application-flowchart)
  - [4.5 UI/UX Design Principles](#45-uiux-design-principles)
  - [4.6 Database Schema](#46-database-schema)
    - [4.6.1 Users & Accounts](#461-users--accounts)
    - [4.6.2 Categories](#462-categories)
    - [4.6.3 Transactions & Transfers](#463-transactions--transfers)
    - [4.6.4 Notifications & Devices](#464-notifications--devices)
  - [4.7 Secure Storage & Token Structure](#47-secure-storage--token-structure)
5. [Development Process](#5-development-process)
  - [5.1 Planning & Wireframing](#51-planning--wireframing)
  - [5.2 Frontend Development](#52-frontend-development)
  - [5.3 Backend Development](#53-backend-development)
  - [5.4 API Integration](#54-api-integration)
  - [5.5 Testing & Debugging](#55-testing--debugging)
6. [Implementation & Deployment](#6-implementation--deployment)
  - [6.1 Development Environment Setup](#61-development-environment-setup)
  - [6.2 Version Control & Collaboration](#62-version-control--collaboration)
  - [6.3 Prototype Demonstration and APK Packaging](#63-prototype-demonstration-and-apk-packaging)
7. [Challenges & Solutions](#7-challenges--solutions)
  - [7.1 Technical Challenges](#71-technical-challenges)
  - [7.2 UI/UX Issues](#72-uiux-issues)
  - [7.3 Performance Testing](#73-performance-testing)
8. [Testing and Quality Assurance](#8-testing-and-quality-assurance)
  - [8.1 Functional Testing](#81-functional-testing)
  - [8.2 Usability Testing](#82-usability-testing)
  - [8.3 Performance Testing](#83-performance-testing)
9. [Results & Evaluation](#9-results--evaluation)
  - [9.1 Key Achievements](#91-key-achievements)
  - [9.2 Lessons Learned](#92-lessons-learned)
  - [9.3 Future Improvements](#93-future-improvements)
10. [Recommendations and Conclusion](#10-recommendations-and-conclusion)
  - [10.1 Recommendations](#101-recommendations)
    - [10.2 Conclusion](#102-conclusion)

- [References](#references)
- [Appendix](#appendix)
- [Plagiarism Report](#plagiarism-report)

---

# 1. Introduction

## Purpose of the Report

This report documents the design, development, and deployment of **Sonsam Saving**, a native Android mobile application for personal finance management and peer-to-peer money transfer. It explains the problem the application solves, the technologies and architecture used to build it, the development process followed, the testing carried out, and the results achieved. The report is intended to give a complete technical picture of the project so that a reader — whether an instructor, a reviewer, or a future developer — can understand *what* was built, *how* it was built, and *why* specific engineering decisions were made.

## 1.1 Objective

The primary objective of the project is to build a reliable, secure, and easy-to-use mobile application that allows an individual to take control of their money in one place. Specifically, the project aims to:

- Allow users to **record income and expenses** quickly and categorise them.
- Provide a **real-time dashboard** showing the current balance and a monthly summary.
- Enable **account-to-account money transfers**, including transfers initiated by scanning a **QR code**.
- Give users **visual analytics** (monthly reports, category breakdowns, spending trends).
- Keep users informed through **push notifications** for transfers, low-balance alerts, and monthly reports.
- Enforce **secure authentication** with email verification, password reset, and token-based sessions.
- Demonstrate a clean, maintainable Android architecture (**MVI + Repository + manual Dependency Injection**) integrated with a live REST backend.

## 1.2 Scope

**In scope:**

- A native Android client built with **Kotlin** and **Jetpack Compose (Material 3)**.
- A cloud-hosted **REST API backend** (NestJS + Prisma + PostgreSQL) consumed by the app.
- Core finance features: authentication, accounts, categories, transactions, transfers, dashboard, reports, notifications, QR generation/scanning, and FCM push notifications.
- Deployment of the backend to a public host and packaging of the app as an installable APK.

**Out of scope:**

- Integration with real banks, card networks, or payment gateways (the "money" in the app is a closed, in-app ledger).
- An iOS client (the data model reserves a `platform` field for future iOS support, but no iOS app is delivered).
- Advanced finance features such as budgeting goals, recurring transactions, multi-currency, or investment tracking (noted as future work in Section 9.3).

---

# 2. Project Overview

## 2.1 App Concept and Purpose

**Sonsam Saving** is a personal finance companion that combines two ideas that are usually found in separate apps:

1. **An expense tracker** — where users log what they earn and spend, and see where their money goes.
2. **A simple wallet/transfer system** — where each user has an account with a unique account number and balance, and can send money to another user's account (optionally by scanning their QR code).

By combining these, every transfer automatically becomes part of the user's financial history, so the dashboard and analytics always reflect the user's true balance. The app focuses on **clarity** (a clean, single-screen overview), **speed** (logging a transaction takes seconds), and **trust** (secure login, low-balance alerts, and transfer confirmations).

## 2.2 Target Audience

- **Students and young professionals** who want a lightweight way to track daily spending without spreadsheets.
- **Users who frequently send small amounts** to friends or family and want those movements recorded automatically.
- **Anyone learning Android development** — the codebase doubles as a clean reference implementation of modern Android architecture (the project ships with a companion `TECHNICAL_GUIDE.md`).

---

# 3. Key Features

> *Figure placeholder:* **[Figure 3.0: Application screen gallery — Login, Dashboard, Add Transaction, Transfer, Analytics, Notifications]**

## 3.1 Income & Expense Tracking

Users can add, edit, and delete transactions. Each transaction has a **type** (income or expense), an **amount**, a **category**, a **date**, and an optional **note**. Transactions can be filtered by type, source (manual vs. transfer), and category, and are listed chronologically. Adding an income or expense immediately updates the account balance and the dashboard.

## 3.2 Account-to-Account Money Transfer

Every user is assigned an **account with a unique account number** (e.g., `ACC-XXXXXXXX-XXXXX`) and a balance. A user can transfer money to another account by entering the receiver's account number, an amount, and an optional note. A successful transfer:

- Debits the sender and credits the receiver atomically on the backend.
- Generates a matching `transfer`-sourced transaction in each user's history.
- Triggers a transfer notification (if enabled).

## 3.3 QR Code Scan & Pay

To avoid typing long account numbers, the app supports QR codes:

- **My QR** — the app fetches the user's account QR (a base64 image returned by the API) and displays it for others to scan.
- **Scan to pay** — using **CameraX** + **ML Kit Barcode Scanning**, the user can scan a recipient's QR code; the decoded account number is auto-filled into the transfer form.

## 3.4 Interactive Dashboard & UI

The home screen presents a **balance hero card**, a monthly income/expense overview, quick actions (Add Income / Add Expense), a month period selector, and a list of recent transactions. The UI is built entirely with **Jetpack Compose + Material 3**, featuring a modern, card-based design with smooth navigation and a custom glassmorphism component style.

## 3.5 Analytics & Reporting

The analytics screen turns raw transactions into insight:

- **Monthly report** — total income, total expense, and net savings for a selected month.
- **Category report** — a breakdown of spending (or income) by category.
- **Trends** — a multi-month trend of income vs. expense.
- **Weekly report** — week-by-week totals within a month.

Users can move between months with a period selector, and all charts update accordingly.

## 3.6 Push Notifications & Smart Alerts

Using **Firebase Cloud Messaging (FCM)**, the app delivers real-time alerts even when it is closed:

- **Transfer alerts** — when money is sent or received.
- **Low-balance alerts** — when the balance drops below a user-defined threshold.
- **Monthly report** — a periodic summary.

Users control each alert type and the low-balance threshold from a **Notification Settings** screen. The device's FCM token is registered with the backend on login and unregistered on logout.

---

# 4. Technology Stack

## 4.1 Development Tools & Frameworks


| Tool / Framework                                                        | Purpose                                                  |
| ----------------------------------------------------------------------- | -------------------------------------------------------- |
| **Android Studio**                                                      | Primary IDE for building, running, and debugging the app |
| **Gradle (Kotlin DSL)** with **Version Catalog** (`libs.versions.toml`) | Build system and centralised dependency management       |
| **Jetpack Compose (BOM 2024.09.00)**                                    | Declarative UI toolkit                                   |
| **Material 3**                                                          | Design system / component library                        |
| **Navigation Compose 2.7.7**                                            | In-app screen navigation                                 |
| **Retrofit 2.9.0 / OkHttp 4.11.0 / Gson 2.10.1**                        | REST networking and JSON parsing                         |
| **DataStore Preferences 1.0.0**                                         | Local persistence of JWT tokens                          |
| **CameraX 1.4.2 + ML Kit Barcode 17.3.0**                               | QR code scanning                                         |
| **Firebase Cloud Messaging (BoM 33.7.0)**                               | Push notifications                                       |
| **NestJS + Prisma**                                                     | Backend framework and ORM                                |
| **Render**                                                              | Cloud hosting for the backend API                        |
| **Git / GitHub**                                                        | Version control and collaboration                        |


## 4.2 Programming Languages Used

- **Kotlin 2.2.10** — the entire Android client (UI, view models, networking, models). Kotlin was chosen for its null-safety, coroutines (for asynchronous API calls), and first-class Jetpack Compose support.
- **TypeScript** — the backend REST API (NestJS).
- **SQL / Prisma Schema Language** — database schema definition and migrations (PostgreSQL).

Build configuration highlights:

```kotlin
// app/build.gradle.kts
android {
    namespace = "com.example.sonam_saving"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.sonam_saving"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
}
```

## 4.3 Database & Backend Services

The backend is a **NestJS** REST API using **Prisma ORM** over a **PostgreSQL (Prisma Postgres)** database, deployed publicly on **Render**:

```
Base URL: https://sansom-saving-api.onrender.com/api/
```

Responses follow a consistent **envelope** format so the client can handle them uniformly:

```json
{
  "statusCode": 200,
  "message": "Success",
  "data": { /* payload */ },
  "error": null
}
```

Authentication is **JWT-based**: the client stores the access token in DataStore and attaches it as a `Bearer` token on every request through an OkHttp interceptor.

## 4.4 System Design & Architecture

The Android app follows a layered, **MVI-style** architecture combined with the **Repository pattern** and a **manual Dependency Injection** container (`ServiceLocator`):

```
┌──────────────────────────────────────────────┐
│  UI Layer — Jetpack Compose Screens           │
│  (DashboardScreen, TransferScreen, …)         │
└───────────────┬──────────────────────────────┘
                │  Intents ↑   State ↓
┌───────────────┴──────────────────────────────┐
│  Presentation Layer — ViewModels (MVI)        │
│  (DashboardViewModel, TransferViewModel, …)   │
└───────────────┬──────────────────────────────┘
                │  calls
┌───────────────┴──────────────────────────────┐
│  Domain Layer — FinanceRepository (interface) │
└───────────────┬──────────────────────────────┘
                │  implemented by
┌───────────────┴──────────────────────────────┐
│  Data Layer                                   │
│  ApiFinanceRepository  ↔  Retrofit Services   │
│  (+ MockFinanceRepository for offline preview)│
│  DataStore (tokens) · GsonProvider · Mappers  │
└───────────────┬──────────────────────────────┘
                │  HTTPS (JSON envelopes)
┌───────────────┴──────────────────────────────┐
│  Backend — NestJS + Prisma + PostgreSQL       │
└──────────────────────────────────────────────┘
```

Key design decisions:

- **MVI (Model–View–Intent):** each screen has an immutable `State`, a sealed set of `Intent`s, and (where needed) one-off `Effect`s. This makes UI behaviour predictable and testable.
- **Repository interface:** `FinanceRepository` is implemented twice — `ApiFinanceRepository` (real API) and `MockFinanceRepository` (in-memory data) — so the UI can run with or without a live backend by flipping a single flag.
- **DataRefreshBus:** a lightweight app-wide event bus that lets screens silently refresh after a data change (e.g., the dashboard balance updates after a transfer) without reloading on every screen visit.

### 4.4.1 Data Flow Diagram (DFD)

> *Figure placeholder:* **[Figure 4.4.1: Level-0 / Level-1 Data Flow Diagram showing User → App → API → Database and back]**

A textual outline of the main data flow:

```
User → Compose Screen → ViewModel (Intent)
     → Repository → Retrofit Service → OkHttp (+ Auth token)
     → NestJS API → Prisma → PostgreSQL
     ← JSON envelope ← Mapper (DTO → Domain) ← Repository
     ← ViewModel (new State) ← Screen recomposition ← User sees result
```

### 4.4.2 Application Flowchart

> *Figure placeholder:* **[Figure 4.4.2: Application flowchart — Splash → Auth check → (Login/Register) → Main (Dashboard/Transactions/Transfer/Analytics/Settings)]**

High-level navigation flow:

```
App Launch
  └─> Is a valid token stored?
        ├─ No  → Auth flow: Login / Register (→ Verify email) / Forgot password
        └─ Yes → Main app (bottom navigation)
                   ├─ Dashboard (balance, summary, recent)
                   ├─ Transactions (list, filter, add/edit/delete)
                   ├─ Transfer (send money, QR scan, history)
                   ├─ Analytics (monthly/category/trend/weekly)
                   └─ Settings (profile, notifications, logout)
```

## 4.5 UI/UX Design Principles

- **Consistency:** a shared component library (`SonamComponents`, `GlassComponents`) provides reusable cards, buttons, and the period selector so every screen feels the same.
- **Single-glance overview:** the dashboard surfaces the most important number — the balance — at the top, with income/expense context below.
- **Minimal input friction:** adding a transaction uses sensible defaults (today's date, last category), and transfers support QR scanning to avoid typing.
- **Feedback:** loading spinners, empty states, and clear, **user-friendly error messages** (network errors never expose internal URLs).
- **Accessibility & theming:** Material 3 colour roles, readable typography, and consistent spacing.

> *Figure placeholder:* **[Figure 4.5: Wireframes / UI mockups for the main screens]**

## 4.6 Database Schema

The database is defined in `prisma/schema.prisma` (PostgreSQL). The main tables and relationships are described below.

> *Figure placeholder:* **[Figure 4.6: Entity-Relationship Diagram (ERD)]**

### 4.6.1 Users & Accounts

`**users`** — registered users.


| Column                      | Type         | Notes          |
| --------------------------- | ------------ | -------------- |
| `id`                        | BigInt (PK)  | Auto-increment |
| `full_name`                 | VarChar(100) |                |
| `email`                     | VarChar(150) | Unique         |
| `password`                  | VarChar(255) | Hashed         |
| `phone`                     | VarChar(20)  | Optional       |
| `created_at` / `updated_at` | DateTime     |                |


`**accounts**` — one wallet per user (1-to-1).


| Column           | Type                | Notes          |
| ---------------- | ------------------- | -------------- |
| `id`             | BigInt (PK)         |                |
| `user_id`        | BigInt (FK, unique) | → `users.id`   |
| `account_number` | VarChar(20)         | Unique         |
| `balance`        | Decimal(15,2)       | Default `0.00` |


Supporting auth tables: `**pending_registrations**` (holds sign-ups awaiting email verification) and `**email_otps**` (one-time codes for `VERIFY_EMAIL` and `RESET_PASSWORD`).

### 4.6.2 Categories

`**categories**` — user-defined income/expense categories.


| Column       | Type         | Notes                |
| ------------ | ------------ | -------------------- |
| `id`         | BigInt (PK)  |                      |
| `user_id`    | BigInt (FK)  | → `users.id`         |
| `name`       | VarChar(100) |                      |
| `type`       | Enum         | `income` / `expense` |
| `is_deleted` | Boolean      | Soft delete          |


### 4.6.3 Transactions & Transfers

`**transfers**` — account-to-account money movement.


| Column                | Type          | Notes                  |
| --------------------- | ------------- | ---------------------- |
| `id`                  | BigInt (PK)   |                        |
| `sender_account_id`   | BigInt (FK)   | → `accounts.id`        |
| `receiver_account_id` | BigInt (FK)   | → `accounts.id`        |
| `amount`              | Decimal(15,2) |                        |
| `note`                | Text          | Optional               |
| `status`              | Enum          | `completed` / `failed` |


`**transactions**` — every income/expense entry (manual or generated by a transfer).


| Column        | Type                  | Notes                 |
| ------------- | --------------------- | --------------------- |
| `id`          | BigInt (PK)           |                       |
| `user_id`     | BigInt (FK)           | → `users.id`          |
| `account_id`  | BigInt (FK)           | → `accounts.id`       |
| `category_id` | BigInt (FK)           | → `categories.id`     |
| `source`      | Enum                  | `manual` / `transfer` |
| `ref_id`      | BigInt (FK, nullable) | → `transfers.id`      |
| `amount`      | Decimal(15,2)         |                       |
| `type`        | Enum                  | `income` / `expense`  |
| `date`        | Date                  |                       |
| `note`        | Text                  | Optional              |


### 4.6.4 Notifications & Devices

`**notifications**` — in-app notification feed (title, message, `is_read`).
`**notification_settings**` — per-user preferences: `transfer_alert`, `monthly_report`, `low_balance_alert`, and `low_balance_threshold` (default `50.00`).
`**devices**` — FCM push tokens, one row per device (`fcm_token` unique, `platform` = `android`/`ios`).

## 4.7 Secure Storage & Token Structure

The Android client stores sensitive session data locally using **Jetpack DataStore (Preferences)** rather than plain `SharedPreferences`. The token layer is centralised:

- `AppPreferences` — defines a single DataStore instance and the preference keys.
- `TokenStore` — saves/reads/clears the JWT access token.
- `AuthInterceptor` — attaches `Authorization: Bearer <token>` to outgoing requests.
- `TokenAuthenticator` — clears the session and signals the app to return to login on a `401 Unauthorized`.

Push delivery relies on **Firebase Cloud Messaging**: `google-services.json` configures the Firebase project, and `SonsamMessagingService` handles new-token events and incoming messages.

---

# 5. Development Process

## 5.1 Planning & Wireframing

The project began by defining the core user journeys (log money, view balance, transfer, analyse) and sketching wireframes for each screen. The data model was designed first (entities and relationships in Prisma) to ensure the API and UI shared a consistent vocabulary (accounts, transactions, transfers, categories).

> *Figure placeholder:* **[Figure 5.1: Initial wireframes / low-fidelity mockups]**

## 5.2 Frontend Development

The Android client was built screen-by-screen using Jetpack Compose. To allow rapid UI iteration before the backend was ready, the app was first developed against a `**MockFinanceRepository`** (in-memory data) behind the `FinanceRepository` interface. Each feature followed the same MVI pattern: define `State`/`Intent`, build the ViewModel, then the Composable screen. Shared UI components were extracted into a reusable library to keep the look consistent.

## 5.3 Backend Development

In parallel, the **NestJS** backend was implemented with **Prisma** over **PostgreSQL**. It exposes modular endpoints for auth, users, accounts, categories, transactions, transfers, dashboard, reports, notifications, and devices. Business rules — such as atomic balance updates during a transfer and generating a matching transaction on both sides — live in the backend to keep the client thin and trustworthy.

## 5.4 API Integration

Once screens worked on mock data, the app was wired to the live API by swapping the repository implementation to `**ApiFinanceRepository`** (one flag, no UI changes). The networking layer consists of:

- **Retrofit service interfaces** (one per domain) describing the endpoints.
- `**GsonProvider`** with custom adapters for `java.time.Instant` and `LocalDate`.
- `**safeApiCall**` — a single wrapper that converts the JSON envelope into a typed `Result` (`Success` / `Error` / `Unauthorized`) and produces clean, user-friendly error messages.
- **Mappers** that convert network DTOs into domain models used by the UI.

The full set of integrated endpoints:


| Domain            | Endpoints                                                                                                                                         |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Auth**          | `POST auth/register`, `auth/verify-email`, `auth/resend-verification`, `auth/login`, `auth/forgot-password`, `auth/reset-password`, `auth/logout` |
| **Users**         | `GET users/me`, `PUT users/me`                                                                                                                    |
| **Account**       | `GET account/me`, `GET account/qr`                                                                                                                |
| **Categories**    | `GET categories`                                                                                                                                  |
| **Transactions**  | `GET transactions`, `GET transactions/{id}`, `POST transactions`, `PUT transactions/{id}`, `DELETE transactions/{id}`                             |
| **Transfer**      | `POST transfer`, `GET transfer/history`                                                                                                           |
| **Dashboard**     | `GET dashboard/summary`, `GET dashboard/recent`                                                                                                   |
| **Reports**       | `GET reports/monthly`, `reports/category`, `reports/trends`, `reports/weekly`                                                                     |
| **Notifications** | `GET notifications`, `GET notifications/settings`, `PUT notifications/read-all`, `PUT notifications/{id}/read`, `POST notifications/settings`     |
| **Devices (FCM)** | `POST devices`, `POST devices/unregister`                                                                                                         |


## 5.5 Testing & Debugging

Debugging used **Logcat** with an OkHttp logging interceptor to inspect request/response traffic during development. Issues were resolved iteratively (see Section 7), including token storage unification, JSON date parsing, cleartext-traffic configuration for local testing, and real-time balance refresh after transfers.

---

# 6. Implementation & Deployment

## 6.1 Development Environment Setup


| Requirement | Detail                                                                                                 |
| ----------- | ------------------------------------------------------------------------------------------------------ |
| IDE         | Android Studio (latest stable)                                                                         |
| JDK         | Java 11 (source/target compatibility)                                                                  |
| Android SDK | compileSdk 36, minSdk 29, targetSdk 36                                                                 |
| Build       | Gradle (Kotlin DSL) + Version Catalog                                                                  |
| Firebase    | `google-services.json` placed in `app/`                                                                |
| Backend     | Node.js + NestJS + Prisma, PostgreSQL connection string via environment variables (see `.env.example`) |


Steps to run the app:

1. Clone the repository and open the `sonsam-app` project in Android Studio.
2. Ensure `app/google-services.json` is present.
3. Confirm `ApiConfig.BASE_URL` points to the deployed API.
4. Run on an emulator or a physical device (API 29+).

## 6.2 Version Control & Collaboration

The project is managed with **Git** and hosted on **[GitHub repository URL]**. Work was organised into commits per feature, with the Android client and backend kept in separate projects (`sonsam-app` and `sonsam-saving-api`). *[If applicable, describe branch strategy and team member responsibilities here.]*

## 6.3 Prototype Demonstration and APK Packaging

The app is packaged as an installable APK via Android Studio (**Build → Build Bundle(s) / APK(s) → Build APK(s)**) or `./gradlew assembleDebug`. The backend is deployed on Render and is reachable at the base URL above, so the APK works on any device with internet access.

> *Figure placeholder:* **[Figure 6.3: Screenshot of the running app / APK installed on a device]**

---

# 7. Challenges & Solutions

## 7.1 Technical Challenges


| Challenge                                                                                                                         | Solution                                                                                                                                 |
| --------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| **Token storage mismatch** — different parts of the app read/wrote tokens from different stores, breaking authenticated requests. | Centralised all token access into a single `AppPreferences` DataStore used by `TokenStore`, `AuthInterceptor`, and `TokenAuthenticator`. |
| **JSON date parsing** — Gson could not parse `java.time.Instant` / `LocalDate`.                                                   | Added custom `TypeAdapter`s in `GsonProvider`.                                                                                           |
| `**data: null` on success** — some successful responses had no payload and crashed parsing.                                       | Updated `safeApiCall` to treat a null payload as `Success(Unit)`.                                                                        |
| **Local device networking** — `10.0.2.2` works only on the emulator; physical devices failed to connect.                          | Documented and used `adb reverse` / LAN IP for local testing; switched to the deployed HTTPS URL for production.                         |
| **Real-time balance not updating after a transfer.**                                                                              | Introduced a `DataRefreshBus`; repository mutations notify it and screens silently refresh on resume if data changed.                    |


## 7.2 UI/UX Issues


| Issue                                                                                               | Solution                                                                                                                                    |
| --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| Forgot-password flow showed a "password must be at least 8 characters" error on the OTP step.       | Added a dedicated `SubmitCode` intent so the OTP step advances correctly instead of validating the password prematurely.                    |
| The "Send money" screen mixed the QR-scan button into the account-number field, which felt cramped. | Redesigned the screen — moved the scan button next to the Send button and restyled the transfer history to match the app's design language. |
| Error messages leaked the internal API URL/host.                                                    | Replaced raw exception text with friendly messages ("Unable to connect…", "Connection timed out…", "Something went wrong…").                |


## 7.3 Performance Testing

The main performance consideration was backend **cold starts** on Render's free tier (the first request after idle can be slow). The client mitigates this by using a **60-second timeout** and showing a clear loading state, so the first call after inactivity does not appear as a failure. UI performance is kept smooth by using Compose lazy lists and **silent, event-driven refreshes** instead of reloading on every screen visit.

---

# 8. Testing and Quality Assurance

## 8.1 Functional Testing

Each feature was verified manually against expected behaviour:


| Feature                   | Test                          | Expected Result                    |
| ------------------------- | ----------------------------- | ---------------------------------- |
| Register / Verify email   | Sign up, enter OTP            | Account created, can log in        |
| Login                     | Valid / invalid credentials   | Success token / clear error        |
| Add transaction           | Add income & expense          | Balance & dashboard update         |
| Edit / delete transaction | Modify an entry               | List & balance reflect change      |
| Transfer                  | Send to valid/invalid account | Balance updates / validation error |
| QR scan                   | Scan a code                   | Account number auto-filled         |
| Analytics                 | Switch months                 | Reports update correctly           |
| Notifications             | Toggle settings, receive push | Settings saved, push delivered     |
| Logout                    | Log out                       | Session cleared, returns to login  |


## 8.2 Usability Testing

Informal usability checks confirmed that core tasks (logging an expense, sending money, reading the balance) are achievable in a few taps, that error messages are understandable, and that navigation is predictable. *[Add specific tester feedback here if collected.]*

## 8.3 Performance Testing

- **Cold-start handling:** verified the app remains responsive and shows loading state during the backend's first response.
- **List rendering:** transaction and history lists scroll smoothly using lazy composables.
- **Refresh efficiency:** confirmed screens only reload when underlying data actually changes (via `DataRefreshBus`), avoiding redundant network calls.

> *Figure placeholder:* **[Figure 8.3: Test results / screenshots / performance notes]**

---

# 9. Results & Evaluation

## 9.1 Key Achievements

- Delivered a fully functional Android finance app integrated with a live, deployed REST backend.
- Implemented a clean, swappable architecture (MVI + Repository + ServiceLocator) that runs on both mock and real data.
- Built end-to-end secure authentication (email verification, password reset, JWT sessions).
- Implemented real-money-style transfers with atomic balance updates and automatic transaction history.
- Added QR generation/scanning and Firebase push notifications with user-configurable alerts.

## 9.2 Lessons Learned

- **Design the data model first.** A shared vocabulary between API and UI prevented many integration bugs.
- **Abstract the data source early.** The `FinanceRepository` interface allowed UI work to proceed before the API was ready and made the final switch trivial.
- **Networking details matter.** Token storage, date serialization, timeouts, and error messaging each required deliberate handling.
- **Refresh strategy is a UX decision.** Event-driven refresh gives "real-time" feel without wasteful reloads.

## 9.3 Future Improvements

- Budgeting and savings goals; recurring/scheduled transactions.
- Multi-currency support and richer charts.
- Biometric login and encrypted local storage.
- Offline-first caching (e.g., Room) for read access without a connection.
- An iOS client (the backend already reserves a `platform` field).
- Automated unit/UI test coverage and CI.

---

# 10. Recommendations and Conclusion

## 10.1 Recommendations

- **Add automated tests** (ViewModel unit tests, repository tests, and Compose UI tests) to protect against regressions as features grow.
- **Move the backend to a paid/always-on tier** to eliminate cold-start latency in production.
- **Strengthen security** with token refresh/rotation, rate limiting, and encrypted local storage.
- **Introduce analytics/crash reporting** (e.g., Firebase Crashlytics) to monitor real-world usage and stability.

## 10.2 Conclusion

Sonsam Saving demonstrates a complete, modern mobile application — from a well-structured PostgreSQL data model and a NestJS REST API to a polished Kotlin/Jetpack Compose client integrated through a clean, testable architecture. The project meets its objectives: users can track their money, transfer funds, analyse their spending, and stay informed through notifications, all within a secure and responsive app. Just as importantly, the engineering approach (clear layering, a swappable repository, centralised networking, and event-driven refresh) makes the codebase maintainable and extensible, providing a strong foundation for the future improvements outlined above.

---

# References

> *Replace/extend with the citation style required by your course (APA, IEEE, etc.).*

1. Android Developers — *Jetpack Compose documentation.* [https://developer.android.com/jetpack/compose](https://developer.android.com/jetpack/compose)
2. Android Developers — *Guide to app architecture.* [https://developer.android.com/topic/architecture](https://developer.android.com/topic/architecture)
3. Android Developers — *DataStore.* [https://developer.android.com/topic/libraries/architecture/datastore](https://developer.android.com/topic/libraries/architecture/datastore)
4. Android Developers — *CameraX.* [https://developer.android.com/training/camerax](https://developer.android.com/training/camerax)
5. Google — *ML Kit Barcode Scanning.* [https://developers.google.com/ml-kit/vision/barcode-scanning](https://developers.google.com/ml-kit/vision/barcode-scanning)
6. Square — *Retrofit.* [https://square.github.io/retrofit/](https://square.github.io/retrofit/) and *OkHttp.* [https://square.github.io/okhttp/](https://square.github.io/okhttp/)
7. Firebase — *Cloud Messaging (FCM).* [https://firebase.google.com/docs/cloud-messaging](https://firebase.google.com/docs/cloud-messaging)
8. NestJS — *Documentation.* [https://docs.nestjs.com/](https://docs.nestjs.com/)
9. Prisma — *Documentation.* [https://www.prisma.io/docs](https://www.prisma.io/docs)
10. Kotlin — *Language documentation.* [https://kotlinlang.org/docs/home.html](https://kotlinlang.org/docs/home.html)

---

# Appendix

- **Appendix A — Repository links:** Android app `[GitHub URL]`, Backend API `[GitHub URL]`.
- **Appendix B — API base URL:** `https://sansom-saving-api.onrender.com/api/`
- **Appendix C — Environment variables:** see `.env.example` in the backend repository.
- **Appendix D — Companion document:** `TECHNICAL_GUIDE.md` (beginner-friendly walkthrough of the codebase).
- **Appendix E — Screenshots:** *[insert full-resolution app screenshots]*
- **Appendix F — Diagrams:** *[insert DFD, flowchart, ERD, wireframes referenced above]*

