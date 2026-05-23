# 📝 Complete Guide: How to Write Code in 3 Page Files

Every page in this app has **3 files** following the **MVI (Model-View-Intent)** pattern.

---

## 🎯 The 3 Files Per Page

```
presentation/
└── your_page_name/
    ├── YourPageContract.kt        ← File 1: State/Intent/Effect
    ├── YourPageViewModel.kt       ← File 2: Business Logic
    └── YourPageScreen.kt          ← File 3: UI Components
```

---

## 📋 File 1: YourPageContract.kt

### **Purpose:** Define what the page needs

**Contains 3 things:**
1. **State** - What to show on screen
2. **Intent** - What user does
3. **Effect** - Side effects (navigation, toast)

### **Example Template:**

```kotlin
package com.example.sonam_saving.presentation.your_page_name

// STATE: What to display on screen
data class YourPageState(
    val isLoading: Boolean = false,
    val data: List<String> = emptyList(),      // Your data
    val error: String? = null,                 // Error message
    val selectedItem: String? = null           // Current selection
)

// INTENT: What user does
sealed class YourPageIntent {
    object LoadData               // User triggered load
    data class SelectItem(val item: String)   // User selected something
    object Retry                  // User retried after error
    object ClearError             // User dismissed error
}

// EFFECT: One-time events
sealed class YourPageEffect {
    data class NavigateTo(val route: String)  // Go to another page
    data class ShowToast(val message: String) // Show popup message
    data class ShowError(val error: String)   // Show error
}
```

### **Real Example (Dashboard):**

```kotlin
package com.example.sonam_saving.presentation.dashboard

data class DashboardState(
    val isLoading: Boolean = false,
    val totalBalance: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val savingGoals: Int = 0,
    val error: String? = null
)

sealed class DashboardIntent {
    object LoadDashboard
    object Refresh
    object GoToSettings
}

sealed class DashboardEffect {
    data class NavigateTo(val route: String)
    data class ShowToast(val message: String)
}
```

---

## 🧠 File 2: YourPageViewModel.kt

### **Purpose:** Handle business logic & state changes

**Extends:** `BaseViewModel<State, Intent, Effect>`

**Key Functions:**
- `handleIntent()` - Process user actions
- `setState()` - Update state
- `sendEffect()` - Send one-time events

### **Example Template:**

```kotlin
package com.example.sonam_saving.presentation.your_page_name

import com.example.sonam_saving.presentation.base.BaseViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class YourPageViewModel : BaseViewModel<YourPageState, YourPageIntent, YourPageEffect>() {
    
    override fun createInitialState(): YourPageState = YourPageState()

    override fun handleIntent(intent: YourPageIntent) {
        when (intent) {
            is YourPageIntent.LoadData -> loadData()
            is YourPageIntent.SelectItem -> selectItem(intent.item)
            YourPageIntent.Retry -> retry()
            YourPageIntent.ClearError -> clearError()
        }
    }

    // Load data from API or database
    private fun loadData() {
        setState { copy(isLoading = true) }
        
        viewModelScope.launch {
            try {
                // Your data fetching logic here
                val result = fetchDataFromAPI()
                
                setState { 
                    copy(
                        isLoading = false,
                        data = result
                    ) 
                }
            } catch (e: Exception) {
                setState { 
                    copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error"
                    ) 
                }
            }
        }
    }

    // Handle selection
    private fun selectItem(item: String) {
        setState { copy(selectedItem = item) }
        sendEffect(YourPageEffect.ShowToast("Selected: $item"))
    }

    // Retry failed operation
    private fun retry() {
        loadData()
    }

    // Clear error message
    private fun clearError() {
        setState { copy(error = null) }
    }

    // Your data source
    private suspend fun fetchDataFromAPI(): List<String> {
        // Call API, database, or other source
        return listOf("Item 1", "Item 2", "Item 3")
    }
}
```

### **Real Example (Dashboard ViewModel):**

```kotlin
class DashboardViewModel : BaseViewModel<DashboardState, DashboardIntent, DashboardEffect>() {
    
    override fun createInitialState() = DashboardState()

    override fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.LoadDashboard -> loadDashboard()
            DashboardIntent.Refresh -> loadDashboard()
            DashboardIntent.GoToSettings -> navigateToSettings()
        }
    }

    private fun loadDashboard() {
        setState { copy(isLoading = true) }
        
        viewModelScope.launch {
            try {
                // Simulate API call
                delay(1000)
                
                setState {
                    copy(
                        isLoading = false,
                        totalBalance = 5000.0,
                        monthlyExpense = 1200.0,
                        savingGoals = 3
                    )
                }
            } catch (e: Exception) {
                setState {
                    copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    private fun navigateToSettings() {
        sendEffect(YourPageEffect.NavigateTo("settings"))
    }
}
```

---

## 🎨 File 3: YourPageScreen.kt

### **Purpose:** Draw the UI using Jetpack Compose

**What it does:**
- Displays State on screen
- Captures user intents (button clicks, etc.)
- Shows effects (navigation, toast)

### **Example Template:**

```kotlin
package com.example.sonam_saving.presentation.your_page_name

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun YourPageScreen(
    viewModel: YourPageViewModel,
    onNavigate: (route: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Get current state
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Handle effects (one-time events)
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is YourPageEffect.NavigateTo -> onNavigate(effect.route)
                is YourPageEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is YourPageEffect.ShowError -> {
                    Toast.makeText(context, effect.error, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Main UI
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Your Page Title") }
            )
        }
    ) { paddingValues ->
        when {
            state.isLoading -> {
                // Show loading spinner
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            state.error != null -> {
                // Show error
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Error: ${state.error}")
                        Button(onClick = { 
                            viewModel.onIntent(YourPageIntent.Retry) 
                        }) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> {
                // Show content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Display your data
                    state.data.forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.onIntent(
                                        YourPageIntent.SelectItem(item)
                                    )
                                }
                        ) {
                            Text(
                                text = item,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
```

### **Real Example (Dashboard Screen):**

```kotlin
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigate: (route: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DashboardEffect.NavigateTo -> onNavigate(effect.route)
                is DashboardEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Dashboard") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Total Balance: $${state.totalBalance}", 
                 style = MaterialTheme.typography.headlineMedium)
            Text("Monthly Expense: $${state.monthlyExpense}")
            Text("Saving Goals: ${state.savingGoals}")
            
            Button(onClick = { 
                viewModel.onIntent(DashboardIntent.GoToSettings)
            }) {
                Text("Go to Settings")
            }
        }
    }
}
```

---

## 🔄 How They Work Together

```
YourPageScreen (UI)
    ↓
User clicks button
    ↓
onIntent(YourPageIntent.SelectItem)
    ↓
YourPageViewModel.handleIntent()
    ↓
setState { copy(...) }  ← Updates state
    ↓
YourPageState updates
    ↓
YourPageScreen sees new state
    ↓
UI redraws automatically ✨
```

---

## 📋 Step-by-Step: Create a New Page

### **Step 1: Create the Contract** (YourPageContract.kt)
```kotlin
data class YourPageState(...)
sealed class YourPageIntent { ... }
sealed class YourPageEffect { ... }
```

### **Step 2: Create the ViewModel** (YourPageViewModel.kt)
```kotlin
class YourPageViewModel : BaseViewModel<...>() {
    override fun createInitialState() = ...
    override fun handleIntent(intent: YourPageIntent) { ... }
}
```

### **Step 3: Create the Screen** (YourPageScreen.kt)
```kotlin
@Composable
fun YourPageScreen(
    viewModel: YourPageViewModel,
    onNavigate: (route: String) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Build UI with state
}
```

### **Step 4: Add to Navigation** (AppNavigation.kt)
```kotlin
// Add to navItems list and when expression
```

---

## 💡 Pro Tips

### **1. State Should Be Immutable**
```kotlin
// ✅ GOOD - Using data class copy()
setState { copy(isLoading = false) }

// ❌ BAD - Modifying directly
state.isLoading = false
```

### **2. One Intent Per User Action**
```kotlin
// ✅ GOOD
sealed class Intent {
    object LoadData
    data class SelectItem(val id: Int)
}

// ❌ BAD - Too generic
sealed class Intent {
    data class DoSomething(val params: String)
}
```

### **3. Effects Are For One-Time Events**
```kotlin
// ✅ GOOD - Use Effect for navigation
sendEffect(Effect.NavigateTo("details"))

// ❌ BAD - Use State for navigation
setState { copy(navigateTo = "details") }
```

### **4. Suspend Functions in ViewModel**
```kotlin
// ✅ GOOD
private suspend fun loadData() {
    val result = apiService.fetchData()
}

// Use inside viewModelScope.launch { }
```

### **5. Remember LaunchedEffect**
```kotlin
// Load data when screen appears
LaunchedEffect(Unit) {
    viewModel.onIntent(YourPageIntent.LoadData)
}

// Or handle effects
LaunchedEffect(Unit) {
    viewModel.effect.collect { effect ->
        // Process effect
    }
}
```

---

## 🎓 Common Patterns

### **Pattern 1: Loading State**
```kotlin
when {
    state.isLoading -> CircularProgressIndicator()
    state.error != null -> ErrorMessage(state.error)
    else -> ContentUI(state.data)
}
```

### **Pattern 2: List Items**
```kotlin
LazyColumn {
    items(state.items) { item ->
        ItemCard(
            item = item,
            onClick = { 
                viewModel.onIntent(Intent.SelectItem(item.id))
            }
        )
    }
}
```

### **Pattern 3: Form Input**
```kotlin
var textInput by remember { mutableStateOf("") }

TextField(
    value = textInput,
    onValueChange = { textInput = it }
)

Button(onClick = {
    viewModel.onIntent(Intent.SubmitForm(textInput))
}) {
    Text("Submit")
}
```

### **Pattern 4: Navigation After Action**
```kotlin
override fun handleIntent(intent: YourPageIntent) {
    when (intent) {
        YourPageIntent.Save -> {
            // Save data
            sendEffect(Effect.NavigateTo("success_page"))
        }
    }
}
```

---

## 📚 Example Files in Your Project

Already implemented pages you can learn from:

```
presentation/
├── dashboard/
│   ├── DashboardContract.kt       ← Study this
│   ├── DashboardViewModel.kt      ← Study this
│   └── DashboardScreen.kt         ← Study this
│
├── qr_scanner/
│   ├── QrScannerContract.kt
│   ├── QrScannerViewModel.kt
│   └── QrScannerScreen.kt
│
└── settings/
    ├── SettingsContract.kt
    ├── SettingsViewModel.kt
    └── SettingsScreen.kt
```

Open any of these to see real examples!

---

## ✅ Checklist When Creating a Page

- [ ] Contract has State with all needed data
- [ ] Contract has Intent for all user actions
- [ ] Contract has Effect for navigation/toasts
- [ ] ViewModel extends BaseViewModel
- [ ] ViewModel implements handleIntent()
- [ ] ViewModel has suspend functions for async work
- [ ] ViewModel sends effects properly
- [ ] Screen collects state with collectAsStateWithLifecycle()
- [ ] Screen has LaunchedEffect for handling effects
- [ ] Screen has proper error/loading states
- [ ] Screen UI matches Figma/design
- [ ] Page added to AppNavigation

---

## 🚀 Ready to Code!

Now you understand the 3-file structure:

1. **Contract** - What the page is
2. **ViewModel** - How it works
3. **Screen** - How it looks

Pick any page and start coding! 🎉
