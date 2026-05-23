# Sonam Saving App - Project Flow Documentation

## 📱 Project Overview

**Sonam Saving** is an Android savings goal tracking application built with **MVI (Model–View–Intent) architecture** using **Kotlin** and **Jetpack Compose**.

The app helps users:
- Create and manage multiple saving goals
- Track progress towards each goal
- View total savings progress across all goals
- Navigate between different screens (future features)

---

## 🏗️ Architecture Pattern: MVI (Model–View–Intent)

This project implements a **unidirectional data flow (UDF)** where:

```
User Action → Intent → ViewModel (Reducer) → State → UI (Compose)
                          ↑______________________________|
```

### Key Components:
- **State**: Immutable data class representing the UI snapshot
- **Intent**: User actions/events (LoadGoals, GoalClicked, etc.)
- **Effect**: One-time events like navigation or toasts
- **ViewModel**: Processes intents and updates state
- **View (Composable)**: Renders state and sends intents

---

## 📂 Project Structure

```
app/
├── src/main/
│   ├── java/com/example/sonam_saving/
│   │   ├── MainActivity.kt                     # App entry point
│   │   ├── core/
│   │   │   └── base/
│   │   │       └── BaseViewModel.kt            # Base MVI ViewModel
│   │   ├── domain/                             # Business logic layer
│   │   │   ├── model/
│   │   │   │   └── SavingGoal.kt              # Data model
│   │   │   ├── repository/
│   │   │   │   └── SavingRepository.kt        # Repository interface
│   │   │   └── usecase/
│   │   │       └── GetSavingGoalsUseCase.kt  # Business logic
│   │   ├── data/                              # Data layer
│   │   │   └── repository/
│   │   │       └── SavingRepositoryImpl.kt    # Repository implementation
│   │   ├── presentation/                      # UI layer (MVI)
│   │   │   └── home/
│   │   │       ├── HomeContract.kt            # State + Intent + Effect
│   │   │       ├── HomeViewModel.kt           # ViewModel
│   │   │       ├── HomeScreen.kt              # Composable UI
│   │   │       └── components/
│   │   │           └── SavingGoalCard.kt     # Reusable component
│   │   └── ui/theme/
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
│   └── res/                                    # Resources
```

---

## 🔄 Data Flow Step-by-Step

### 1. **App Launch** (MainActivity.kt)
```
MainActivity onCreate() 
  → Creates Repository
  → Creates UseCase (injected with Repository)
  → Creates ViewModel (injected with UseCase)
  → Renders HomeScreen
```

### 2. **HomeScreen Initialization**
```
HomeScreen Composable
  ├─ Collects State from ViewModel
  ├─ Sets up Effect listener (LaunchedEffect)
  └─ Renders UI based on State
```

### 3. **Loading Saving Goals**
```
Init Block in HomeViewModel
  → handleIntent(LoadSavingGoals)
    → setState { isLoading = true }
    → Calls getSavingGoalsUseCase()
      → Repository.getSavingGoals()
        → Returns mock data (3 sample goals)
      → On Success: setState { isLoading = false, goals = [...] }
      → On Error: setState { error = message }, sendEffect(ShowError)
```

### 4. **User Interaction Flow**

**Example: Click on a Saving Goal**
```
User clicks SavingGoalCard
  ↓
onIntent(HomeIntent.GoalClicked(goalId))
  ↓
ViewModel.handleIntent()
  ↓
navigateToDetail(goalId)
  ↓
sendEffect(HomeEffect.NavigateToDetail(goalId))
  ↓
HomeScreen's LaunchedEffect catches the effect
  ↓
onNavigateToDetail callback (currently TODO in MainActivity)
```

**Example: Click Add Goal Button**
```
User clicks FloatingActionButton
  ↓
onIntent(HomeIntent.AddGoalClicked)
  ↓
ViewModel.handleIntent()
  ↓
navigateToAddGoal()
  ↓
sendEffect(HomeEffect.NavigateToAddGoal)
  ↓
HomeScreen catches effect and calls onNavigateToAddGoal callback
```

---

## 🎯 State Management - Home Feature

### **HomeState** (Immutable)
```kotlin
data class HomeState(
    val isLoading: Boolean = false,           // Loading indicator
    val savingGoals: List<SavingGoal> = [],   // List of goals
    val error: String? = null,                // Error message
    val totalSaved: Double = 0.0,             // Sum of all current amounts
    val totalTarget: Double = 0.0             // Sum of all target amounts
)
```

### **HomeIntent** (User Actions)
```kotlin
sealed class HomeIntent {
    object LoadSavingGoals        // Load goals on init
    object RefreshGoals           // Manual refresh
    data class GoalClicked(...)   // Navigate to detail
    object AddGoalClicked         // Navigate to add goal
}
```

### **HomeEffect** (One-time Events)
```kotlin
sealed class HomeEffect {
    data class NavigateToDetail(...)  // Navigate with goal ID
    object NavigateToAddGoal          // Navigate to add screen
    data class ShowError(...)         // Show error toast
}
```

---

## 📊 UI Rendering Logic

### **HomeScreen Composable States:**

1. **Loading State**
   - Shows `CircularProgressIndicator`

2. **Error State**
   - Shows error message
   - Retry button triggers `HomeIntent.RefreshGoals`

3. **Empty State**
   - Shows "No saving goals yet" message

4. **Content State** (Success)
   - Displays `SummaryCard` (total progress)
   - Lists `SavingGoalCard` items in `LazyColumn`
   - Each card is clickable → sends `GoalClicked` intent
   - FloatingActionButton → sends `AddGoalClicked` intent

---

## 🔑 Key Classes & Responsibilities

### **BaseViewModel** (Generic MVI Base)
```kotlin
abstract class BaseViewModel<S, I, E>(initialState: S) : ViewModel()
```
- Manages `StateFlow<State>` for UI observation
- Manages `Channel<Effect>` for one-time events
- Provides `setState()` for immutable state updates
- Provides `sendEffect()` for triggering side effects

### **HomeViewModel** (Feature Implementation)
```kotlin
class HomeViewModel(private val getSavingGoalsUseCase: GetSavingGoalsUseCase)
```
- Inherits from `BaseViewModel<HomeState, HomeIntent, HomeEffect>`
- Processes all intents via `handleIntent()`
- Loads goals, handles errors, triggers navigation effects

### **GetSavingGoalsUseCase** (Business Logic)
```kotlin
class GetSavingGoalsUseCase(private val repository: SavingRepository)
```
- Orchestrates data retrieval
- Returns `Result<List<SavingGoal>>`
- Separates business logic from UI

### **SavingRepositoryImpl** (Data Layer)
```kotlin
class SavingRepositoryImpl : SavingRepository
```
- Currently returns mock data (3 sample goals)
- Will be replaced with Room DB or API calls
- Provides `getSavingGoals()` and `getSavingGoalById()`

---

## 🌊 Complete User Journey

```mermaid
App Start
    ↓
MainActivity.onCreate()
    ├─ Creates Dependency Chain (Repo → UseCase → ViewModel)
    └─ Renders HomeScreen
    ↓
HomeScreen Initialization
    ├─ Collects State (initially loading)
    ├─ Sets up Effect Listener
    └─ Renders HomeContent
    ↓
HomeViewModel Init Block
    ├─ Calls handleIntent(LoadSavingGoals)
    ├─ Sets isLoading = true
    ├─ Fetches goals from repository
    └─ Updates state with goals + calculates totals
    ↓
UI Update
    ├─ Shows SummaryCard (total progress)
    ├─ Shows list of SavingGoalCards
    └─ FloatingActionButton visible
    ↓
User Interaction (Click Card)
    ├─ Sends HomeIntent.GoalClicked
    ├─ ViewModel sends HomeEffect.NavigateToDetail
    ├─ LaunchedEffect catches it
    └─ Calls onNavigateToDetail callback (TODO)
    ↓
Navigation (Future)
    └─ Navigate to Detail Screen or Add Screen
```

---

## 💾 Data Model

### **SavingGoal** (Domain Model)
```kotlin
data class SavingGoal(
    val id: String,
    val title: String,
    val description: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val category: String
)
```

**Current Mock Data (3 examples):**
1. Emergency Fund: $5,000 / $10,000 saved
2. Vacation: $1,500 / $3,000 saved
3. New Laptop: $1,000 / $1,500 saved

---

## 🚀 Future Enhancements

Based on the current TODO comments, the app needs:

1. **Navigation Implementation**
   - Detail Screen (view goal details)
   - Add Goal Screen (create new goal)

2. **Persistent Storage**
   - Replace mock data with Room Database
   - Or API integration for backend sync

3. **Additional Features**
   - Edit saving goal
   - Delete saving goal
   - Add transaction history
   - Budget tracking
   - Notifications/reminders

4. **Dependency Injection**
   - Replace manual DI in MainActivity with Hilt

---

## 🔗 Data Flow Summary

| Layer | Component | Responsibility |
|-------|-----------|-----------------|
| **UI** | HomeScreen, Components | Display state, send intents, handle effects |
| **Presentation** | HomeViewModel | Process intents, update state, emit effects |
| | HomeContract | Define State, Intent, Effect types |
| **Domain** | UseCase | Execute business logic |
| | Model | Data structures |
| | Repository (Interface) | Define data contract |
| **Data** | Repository (Impl) | Fetch/manipulate data (mock/DB/API) |

---

## ✅ Benefits of MVI Architecture

✓ **Predictable** - Unidirectional data flow  
✓ **Testable** - Each component independently testable  
✓ **Single Source of Truth** - One state object drives UI  
✓ **Debuggable** - State can be logged and replayed  
✓ **Composable** - Perfect fit with Jetpack Compose  
✓ **Scalable** - Handles complex screens easily  

---

## 📝 Notes

- **Current Status**: Functional home screen with mock data
- **Architecture Pattern**: MVI (Model-View-Intent) with Unidirectional Data Flow
- **UI Framework**: Jetpack Compose with Material3
- **State Management**: StateFlow for state, Channel for effects
- **Dependency Injection**: Manual (future: Hilt)
- **Database**: Mock implementation (future: Room or Backend API)

---

*Last Updated: 2026-05-23*
*Project: Sonam-Saving Android App*
