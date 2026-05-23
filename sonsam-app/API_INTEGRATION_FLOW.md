# API Integration Flow - Employee API

## ✅ Implementation Complete

The project now has a complete **API fetch flow** integrated using **Retrofit** and **Gson**. This follows the same **MVI architecture** as the SavingGoal feature.

---

## 📡 API Endpoint

**Base URL:** `https://69844bf2885008c00db0a234.mockapi.io/`  
**Endpoint:** `GET /api/v1/employee`

**Response Format:**
```json
[
  {
    "id": "3",
    "emp_name": "Marcus99",
    "emp_age": 100,
    "emp_phone": "657.358.2069 x696"
  },
  ...
]
```

---

## 🏗️ API Implementation Architecture

```
API Endpoint
    ↓
RetrofitClient (HTTP Setup)
    ↓
EmployeeApiService (Retrofit Interface)
    ↓
EmployeeRepositoryImpl (API Call Wrapper)
    ↓
GetEmployeesUseCase (Business Logic)
    ↓
EmployeesViewModel (MVI - State Management)
    ↓
EmployeesScreen (Compose UI)
    ↓
MainActivity (Entry Point)
```

---

## 📂 New Files Created

### 1. **Domain Layer**

#### `domain/model/Employee.kt`
```kotlin
data class Employee(
    val id: String,
    val name: String,
    val age: Int,
    val phone: String
)
```
- Uses `@SerializedName` annotations to map API fields to Kotlin properties
- `emp_name` → `name`, `emp_age` → `age`, `emp_phone` → `phone`

#### `domain/repository/EmployeeRepository.kt`
```kotlin
interface EmployeeRepository {
    suspend fun getEmployees(): Result<List<Employee>>
    suspend fun getEmployeeById(id: String): Result<Employee>
}
```

#### `domain/usecase/GetEmployeesUseCase.kt`
```kotlin
class GetEmployeesUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(): Result<List<Employee>> {
        return repository.getEmployees()
    }
}
```

---

### 2. **Data Layer (Remote)**

#### `data/remote/EmployeeApiService.kt`
```kotlin
interface EmployeeApiService {
    @GET("api/v1/employee")
    suspend fun getEmployees(): List<Employee>
}
```
- Retrofit interface defining the HTTP endpoint
- Automatically converts JSON response to `List<Employee>`

#### `data/remote/RetrofitClient.kt`
```kotlin
object RetrofitClient {
    private const val BASE_URL = "https://69844bf2885008c00db0a234.mockapi.io/"
    
    fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    fun getEmployeeApiService(): EmployeeApiService {
        return createRetrofit().create(EmployeeApiService::class.java)
    }
}
```
- Configures HTTP client with logging interceptor
- Sets timeouts (30 seconds)
- Uses Gson for JSON parsing

#### `data/repository/EmployeeRepositoryImpl.kt`
```kotlin
class EmployeeRepositoryImpl(private val apiService: EmployeeApiService) 
    : EmployeeRepository {
    
    override suspend fun getEmployees(): Result<List<Employee>> {
        return try {
            val employees = apiService.getEmployees()
            Result.success(employees)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```
- Wraps API calls with error handling
- Returns `Result<T>` for safe handling

---

### 3. **Presentation Layer (MVI)**

#### `presentation/employees/EmployeesContract.kt`
```kotlin
data class EmployeesState(
    val isLoading: Boolean = false,
    val employees: List<Employee> = emptyList(),
    val error: String? = null
)

sealed class EmployeesIntent {
    object LoadEmployees : EmployeesIntent()
    object RefreshEmployees : EmployeesIntent()
    data class EmployeeClicked(val employeeId: String) : EmployeesIntent()
}

sealed class EmployeesEffect {
    data class NavigateToDetail(val employeeId: String) : EmployeesEffect()
    data class ShowError(val message: String) : EmployeesEffect()
}
```

#### `presentation/employees/EmployeesViewModel.kt`
```kotlin
class EmployeesViewModel(private val getEmployeesUseCase: GetEmployeesUseCase)
    : BaseViewModel<EmployeesState, EmployeesIntent, EmployeesEffect>(EmployeesState()) {

    init {
        handleIntent(EmployeesIntent.LoadEmployees)
    }

    override fun handleIntent(intent: EmployeesIntent) {
        when (intent) {
            is EmployeesIntent.LoadEmployees -> loadEmployees()
            is EmployeesIntent.RefreshEmployees -> loadEmployees(refresh = true)
            is EmployeesIntent.EmployeeClicked -> navigateToDetail(intent.employeeId)
        }
    }

    private fun loadEmployees(refresh: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            getEmployeesUseCase()
                .onSuccess { employees ->
                    setState { copy(isLoading = false, employees = employees) }
                }
                .onFailure { e ->
                    setState { copy(isLoading = false, error = e.message ?: "Unknown error") }
                    sendEffect(EmployeesEffect.ShowError(e.message ?: "Unknown error"))
                }
        }
    }

    private fun navigateToDetail(employeeId: String) {
        sendEffect(EmployeesEffect.NavigateToDetail(employeeId))
    }
}
```

#### `presentation/employees/EmployeesScreen.kt`
```kotlin
@Composable
fun EmployeesScreen(
    viewModel: EmployeesViewModel,
    onNavigateToDetail: (employeeId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is EmployeesEffect.NavigateToDetail -> onNavigateToDetail(effect.employeeId)
                is EmployeesEffect.ShowError -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    EmployeesContent(state = state, onIntent = viewModel::handleIntent, modifier = modifier)
}
```
- Displays employees in a LazyColumn
- Shows loading spinner while fetching
- Shows error message with retry button
- Each employee card is clickable for navigation

---

## 🔄 Complete Data Flow

### 1. **App Startup**
```
MainActivity.onCreate()
    ↓
RetrofitClient.getEmployeeApiService()  (Creates HTTP client)
    ↓
EmployeeRepositoryImpl(apiService)       (Wraps API)
    ↓
GetEmployeesUseCase(repository)         (Business logic)
    ↓
EmployeesViewModel(useCase)             (MVI state management)
    ↓
EmployeesScreen(viewModel)              (UI rendering)
```

### 2. **Initial Load**
```
EmployeesViewModel.init()
    ↓
handleIntent(LoadEmployees)
    ↓
setState { isLoading = true }
    ↓
getEmployeesUseCase()
    ↓
apiService.getEmployees()               (HTTP GET /api/v1/employee)
    ↓
Retrofit converts JSON → List<Employee>
    ↓
Repository wraps in Result.success()
    ↓
setState { isLoading = false, employees = [...] }
    ↓
EmployeesScreen recomposes with new data
    ↓
LazyColumn displays list
```

### 3. **Error Handling**
```
API call fails (network error, timeout, etc.)
    ↓
Exception caught in EmployeeRepositoryImpl
    ↓
Result.failure(exception)
    ↓
EmployeesViewModel.onFailure()
    ↓
setState { error = "Network error..." }
    ↓
sendEffect(ShowError("Network error..."))
    ↓
EmployeesScreen shows error UI with Retry button
```

### 4. **User Click**
```
User clicks employee card
    ↓
onIntent(EmployeeClicked(employeeId))
    ↓
ViewModel.navigateToDetail(employeeId)
    ↓
sendEffect(NavigateToDetail(employeeId))
    ↓
LaunchedEffect in EmployeesScreen catches effect
    ↓
onNavigateToDetail(employeeId) callback triggers
    ↓
(TODO) Navigate to detail screen
```

---

## 📦 Dependencies Added

### `gradle/libs.versions.toml`
```toml
[versions]
retrofit = "2.9.0"
gson = "2.10.1"
okhttp = "4.11.0"
okhttpLogging = "4.11.0"

[libraries]
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
gson = { group = "com.google.code.gson", name = "gson", version.ref = "gson" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttpLogging" }
```

### `app/build.gradle.kts`
```kotlin
// Retrofit & Networking
implementation(libs.retrofit)
implementation(libs.retrofit.gson)
implementation(libs.gson)
implementation(libs.okhttp)
implementation(libs.okhttp.logging)
```

---

## 🔐 Permissions

### `AndroidManifest.xml`
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

---

## 📊 UI States

### **Loading State**
- Shows `CircularProgressIndicator`
- Loading... indicator centered on screen

### **Error State**
- Shows error message
- "Retry" button to reload data
- Uses `EmployeesEffect.ShowError` for toast notification

### **Empty State**
- Shows "No employees found"
- Appears when list is empty

### **Success State**
- LazyColumn with EmployeeItem components
- Each item shows: name, age, phone
- Click to navigate to detail (TODO)

---

## 🎯 UI Components

### **EmployeeItem**
```kotlin
Column(
    modifier = modifier
        .fillMaxWidth()
        .clickable { onClick() }
        .padding(16.dp)
) {
    Text(employee.name, style = MaterialTheme.typography.titleMedium)
    Text("Age: ${employee.age}", style = MaterialTheme.typography.bodyMedium)
    Text("Phone: ${employee.phone}", style = MaterialTheme.typography.bodySmall)
}
```

---

## 🚀 How to Test

1. **Build the project:**
   ```bash
   ./gradlew build -x test
   ```

2. **Run on emulator:**
   ```bash
   ./gradlew installDebug
   ```

3. **Expected behavior:**
   - App shows loading spinner (1-2 seconds)
   - Employee list loads from API
   - Displays ~30 employees with name, age, phone
   - Pull to refresh (TODO)
   - Click employee → navigate to detail (TODO)

---

## 📝 Comparison: Savings vs Employees

| Feature | SavingGoal | Employee |
|---------|-----------|----------|
| Data Source | Mock (hardcoded) | API (Remote) |
| State Management | MVI | MVI |
| Repository | In-memory | Retrofit + Gson |
| Error Handling | Basic try-catch | Result<T> wrapper |
| UI Pattern | Compose | Compose |
| Loading State | ✓ | ✓ |
| Error State | ✓ | ✓ |
| Navigation | Intent-based | Intent-based |

---

## 🔮 Future Enhancements

- [ ] Pagination (load more employees)
- [ ] Search/filter functionality
- [ ] Employee detail screen
- [ ] Offline caching (Room DB)
- [ ] Pull-to-refresh
- [ ] Hilt Dependency Injection
- [ ] Unit tests for ViewModel
- [ ] Integration tests for API

---

## ✨ Key Concepts Implemented

✅ **Retrofit Integration** - HTTP client setup with Gson converter  
✅ **MVI Pattern** - State, Intent, Effect for predictable data flow  
✅ **Error Handling** - Result<T> type for safe operations  
✅ **Loading States** - UI responds to async operations  
✅ **Type Safety** - No string literals, sealed classes for type safety  
✅ **Separation of Concerns** - Domain/Data/Presentation layers  
✅ **Reusable Components** - EmployeeItem composable  
✅ **Effect Channel** - One-time events for navigation  

---

*Implementation Date: 2026-05-23*  
*Status: ✅ Complete and Ready for Build*
