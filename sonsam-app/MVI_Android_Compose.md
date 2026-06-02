# MVI Architecture — Kotlin Android with Jetpack Compose

> **Pattern:** Model–View–Intent (MVI)
> **Stack:** Kotlin · Jetpack Compose · ViewModel · StateFlow · Coroutines · Hilt
> **Level:** Intermediate → Advanced

---

## Table of Contents

1. [What is MVI?](#1-what-is-mvi)
2. [Core Concepts](#2-core-concepts)
3. [Why MVI + Compose?](#3-why-mvi--compose)
4. [MVI vs MVVM — Quick Comparison](#4-mvi-vs-mvvm--quick-comparison)
5. [Project Structure](#5-project-structure)
6. [Implementation — Step by Step](#6-implementation--step-by-step)
7. [Side Effects (ViewEffect)](#7-side-effects-vieweffect)
8. [The Reducer Pattern](#8-the-reducer-pattern)
9. [Navigation in MVI](#9-navigation-in-mvi)
10. [Pros & Cons](#10-pros--cons)
11. [Resources & References](#11-resources--references)

---

## 1. What is MVI?

MVI (Model–View–Intent) is a **unidirectional data flow (UDF)** architecture inspired by reactive programming. It acts as a state machine:

```
User Action → Intent → ViewModel (Reducer) → State → UI (Compose)
                           ↑______________________________|
```

Every user interaction produces an **Intent**, which the ViewModel processes to emit a new immutable **State**, which the UI re-renders automatically.

---

## 2. Core Concepts

| Component | Role |
|-----------|------|
| **Model (State)** | Immutable data class representing the full UI at a point in time. Single Source of Truth. |
| **View** | Composable functions that observe `State` and send `Intent`s. Purely declarative. |
| **Intent** | Sealed class representing all possible user actions or events (not Android `Intent`). |
| **Effect (SideEffect)** | One-time events — navigation, toasts, snackbars. Sent via `Channel` or `SharedFlow`. |
| **Reducer** | Pure function: `(State, Intent) → State`. May also emit an `Effect`. |
| **ViewModel** | Holds `StateFlow<State>`, receives `Intent`s, delegates to Reducer, calls use cases. |

---

## 3. Why MVI + Compose?

Jetpack Compose is **state-driven by design** — the UI is a function of state. MVI's emphasis on immutable `State` and reactive rendering fits perfectly:

- **Unidirectional data flow** — state flows down, events flow up, no bidirectional binding bugs.
- **Single Source of Truth (SSoT)** — one `StateFlow` drives the entire screen.
- **Predictable recomposition** — Compose only re-renders composables whose state changed.
- **Testability** — each layer (Intent, Reducer, ViewModel, Composable) is independently testable.
- **Debuggability** — with one state object you can snapshot, replay, and time-travel debug.

---

## 4. MVI vs MVVM — Quick Comparison

| | MVVM | MVI |
|---|---|---|
| State management | Multiple `LiveData`/`StateFlow` per property | Single immutable `State` data class |
| Data flow | Bidirectional possible | Strictly unidirectional |
| SSoT | Optional / partial | Enforced |
| Boilerplate | Lower | Higher (intentional) |
| Testability | Good | Excellent |
| Complexity | Lower | Higher (worth it for large apps) |
| Compose fit | Good | Excellent |

> **Rule of thumb:** MVVM for simple screens/small apps; MVI for complex screens with many state combinations and large teams.

---

## 5. Project Structure

### Option A — Layer-Based (simpler projects)

```
com.example.app/
├── data/
│   ├── remote/
│   │   ├── ApiService.kt
│   │   └── dto/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   └── dao/
│   ├── repository/
│   │   └── MovieRepository.kt
│   └── model/         ← data-layer models
├── domain/
│   ├── model/         ← domain models
│   ├── repository/    ← repository interfaces
│   └── usecase/
│       └── GetMoviesUseCase.kt
├── presentation/      ← MVI lives here
│   ├── movies/
│   │   ├── MovieContract.kt     ← State + Intent + Effect
│   │   ├── MovieViewModel.kt
│   │   ├── MovieScreen.kt
│   │   └── components/
│   │       ├── MovieCard.kt
│   │       └── MovieList.kt
│   └── detail/
│       ├── DetailContract.kt
│       ├── DetailViewModel.kt
│       └── DetailScreen.kt
├── di/
│   ├── AppModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
├── navigation/
│   └── AppNavGraph.kt
└── ui/theme/
    ├── Color.kt
    ├── Theme.kt
    └── Type.kt
```

### Option B — Feature-Based (recommended for large projects)

```
com.example.app/
├── features/
│   ├── movies/
│   │   ├── data/
│   │   │   ├── MovieApiService.kt
│   │   │   ├── MovieRepositoryImpl.kt
│   │   │   └── dto/
│   │   ├── domain/
│   │   │   ├── Movie.kt
│   │   │   ├── MovieRepository.kt
│   │   │   └── GetMoviesUseCase.kt
│   │   └── presentation/
│   │       ├── MovieContract.kt
│   │       ├── MovieViewModel.kt
│   │       ├── MovieScreen.kt
│   │       └── components/
│   ├── profile/
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   └── settings/
│       └── presentation/
├── core/
│   ├── base/
│   │   └── BaseViewModel.kt   ← shared MVI base
│   ├── network/
│   ├── ui/
│   │   └── theme/
│   └── utils/
├── di/
│   └── AppModule.kt
└── navigation/
    └── AppNavGraph.kt
```

---

## 6. Implementation — Step by Step

### Step 1 — Define the Contract (State + Intent + Effect)

```kotlin
// presentation/movies/MovieContract.kt

// STATE — the complete UI snapshot, immutable
data class MovieState(
    val isLoading: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val error: String? = null,
    val searchQuery: String = ""
)

// INTENT — all possible user actions / triggers
sealed class MovieIntent {
    object LoadMovies : MovieIntent()
    data class SearchMovies(val query: String) : MovieIntent()
    data class MovieClicked(val id: Int) : MovieIntent()
    object RefreshMovies : MovieIntent()
}

// EFFECT — one-time events (not persistent UI state)
sealed class MovieEffect {
    data class NavigateToDetail(val movieId: Int) : MovieEffect()
    data class ShowError(val message: String) : MovieEffect()
    object ShowSnackbar : MovieEffect()
}
```

### Step 2 — Create a Base ViewModel

```kotlin
// core/base/BaseViewModel.kt
abstract class BaseViewModel<S, I, E>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effect = Channel<E>(Channel.BUFFERED)
    val effect: Flow<E> = _effect.receiveAsFlow()

    protected fun setState(reducer: S.() -> S) {
        _state.update { it.reducer() }
    }

    protected fun sendEffect(effect: E) {
        viewModelScope.launch { _effect.send(effect) }
    }

    abstract fun handleIntent(intent: I)
}
```

### Step 3 — Implement the ViewModel

```kotlin
// presentation/movies/MovieViewModel.kt
@HiltViewModel
class MovieViewModel @Inject constructor(
    private val getMoviesUseCase: GetMoviesUseCase
) : BaseViewModel<MovieState, MovieIntent, MovieEffect>(MovieState()) {

    init {
        handleIntent(MovieIntent.LoadMovies)
    }

    override fun handleIntent(intent: MovieIntent) {
        when (intent) {
            is MovieIntent.LoadMovies    -> loadMovies()
            is MovieIntent.SearchMovies  -> searchMovies(intent.query)
            is MovieIntent.MovieClicked  -> navigateToDetail(intent.id)
            is MovieIntent.RefreshMovies -> loadMovies(refresh = true)
        }
    }

    private fun loadMovies(refresh: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            getMoviesUseCase()
                .onSuccess { movies ->
                    setState { copy(isLoading = false, movies = movies) }
                }
                .onFailure { e ->
                    setState { copy(isLoading = false, error = e.message) }
                    sendEffect(MovieEffect.ShowError(e.message ?: "Unknown error"))
                }
        }
    }

    private fun searchMovies(query: String) {
        setState { copy(searchQuery = query) }
        viewModelScope.launch {
            getMoviesUseCase(query = query)
                .onSuccess { movies -> setState { copy(movies = movies) } }
        }
    }

    private fun navigateToDetail(id: Int) {
        sendEffect(MovieEffect.NavigateToDetail(id))
    }
}
```

### Step 4 — Build the Composable Screen

```kotlin
// presentation/movies/MovieScreen.kt
@Composable
fun MovieScreen(
    viewModel: MovieViewModel = hiltViewModel(),
    onNavigateToDetail: (Int) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Collect one-time effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MovieEffect.NavigateToDetail -> onNavigateToDetail(effect.movieId)
                is MovieEffect.ShowError        -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                is MovieEffect.ShowSnackbar     -> { /* show snackbar */ }
            }
        }
    }

    MovieContent(
        state = state,
        onIntent = viewModel::handleIntent
    )
}

@Composable
private fun MovieContent(
    state: MovieState,
    onIntent: (MovieIntent) -> Unit
) {
    Scaffold { padding ->
        when {
            state.isLoading -> CircularProgressIndicator(Modifier.fillMaxSize().wrapContentSize())
            state.error != null -> ErrorView(message = state.error, onRetry = { onIntent(MovieIntent.LoadMovies) })
            else -> MovieList(
                movies = state.movies,
                onMovieClick = { onIntent(MovieIntent.MovieClicked(it)) }
            )
        }
    }
}
```

### Step 5 — Use Cases (Domain Layer)

```kotlin
// domain/usecase/GetMoviesUseCase.kt
class GetMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(query: String? = null): Result<List<Movie>> {
        return repository.getMovies(query)
    }
}
```

---

## 7. Side Effects (ViewEffect)

Side effects are **one-time events** that should not be stored in `State` (they don't belong to the UI snapshot):

| Use `State` for | Use `Effect` for |
|---|---|
| Loading spinner | Navigation to another screen |
| List of items | Show Toast / Snackbar |
| Error message in UI | Play sound / vibrate |
| Search query text | Show bottom sheet once |

```kotlin
// Correct: Channel for fire-and-forget effects
private val _effect = Channel<E>(Channel.BUFFERED)

// In Compose: collect in LaunchedEffect
LaunchedEffect(Unit) {
    viewModel.effect.collect { effect -> /* handle */ }
}
```

> **Why `Channel` not `SharedFlow`?** Channel guarantees each effect is consumed exactly once. `SharedFlow` can miss effects if the collector isn't active, or replay them.

---

## 8. The Reducer Pattern

The **Reducer** is a pure function that takes the current state and an intent/event and returns a new state:

```kotlin
// Optional: extract reduce() into a dedicated Reducer class
class MovieReducer {
    fun reduce(state: MovieState, event: MovieEvent): Pair<MovieState, MovieEffect?> {
        return when (event) {
            is MovieEvent.MoviesLoaded -> state.copy(movies = event.movies, isLoading = false) to null
            is MovieEvent.LoadingStarted -> state.copy(isLoading = true, error = null) to null
            is MovieEvent.ErrorOccurred -> state.copy(isLoading = false, error = event.message) to
                MovieEffect.ShowError(event.message)
            is MovieEvent.MovieClicked -> state to MovieEffect.NavigateToDetail(event.id)
        }
    }
}
```

Benefits: pure (no side effects), fully testable without mocking, readable contract between UI and ViewModel.

---

## 9. Navigation in MVI

```kotlin
// navigation/AppNavGraph.kt
@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = "movies") {
        composable("movies") {
            MovieScreen(
                onNavigateToDetail = { id ->
                    navController.navigate("detail/$id")
                }
            )
        }
        composable("detail/{movieId}", arguments = listOf(navArgument("movieId") { type = NavType.IntType })) { backStack ->
            val id = backStack.arguments?.getInt("movieId") ?: return@composable
            DetailScreen(movieId = id, onBack = { navController.popBackStack() })
        }
    }
}
```

> **Best practice:** Navigation is always triggered via a `ViewEffect`, never directly from inside a composable's event handler. This keeps the composable stateless and testable.

---

## 10. Pros & Cons

### Pros

- Predictable and traceable state changes (great for debugging)
- Single Source of Truth — no stale UI state
- Perfect match for Jetpack Compose's state-driven model
- Easy to test: pure Reducer, isolated ViewModel, preview-friendly State
- Scales well for large apps and teams
- Supports time-travel debugging and state logging

### Cons

- More boilerplate: `State`, `Intent`, `Effect`, `Reducer` per screen
- Steeper learning curve for teams unfamiliar with reactive patterns
- Overkill for simple screens (a settings toggle doesn't need MVI)
- Can over-engineer: not every app needs a strict Reducer class

---

## 11. Resources & References

### Articles

- [5 Steps to Implement MVI with Jetpack Compose — kt.academy](https://blog.kotlin-academy.com/5-steps-to-implement-mvi-architecture-with-jetpack-compose-383c4f72406f)
- [A Robust MVI Implementation — ProAndroidDev](https://proandroiddev.com/a-robust-mvi-with-jetpack-compose-e08882d2c4ff)
- [MVI Architecture Pattern in Android — Medium CodeElevation](https://medium.com/codeelevation/mvi-architecture-pattern-in-android-with-jetpack-compose-336012a59ed4)

### GitHub Repos

- [Jetpack-Compose-MVI-Demo](https://github.com/RivuChk/Jetpack-Compose-MVI-Demo) — minimal MVI demo
- [compose-mvi-2025](https://github.com/BoltUIX/compose-mvi-2025) — 2025 template with Hilt + Retrofit
- [mvi-architecture topic on GitHub](https://github.com/topics/mvi-architecture?l=kotlin)

### Official Docs

- [Android App Architecture Guide](https://developer.android.com/topic/architecture)
- [Jetpack Compose State](https://developer.android.com/jetpack/compose/state)
- [StateFlow & SharedFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)
- [Hilt Dependency Injection](https://developer.android.com/training/dependency-injection/hilt-android)

### Hands-On Projects to Build

1. **Counter App** — simplest possible MVI: `Increment` / `Decrement` intents, single `count` state
2. **Notes App** — CRUD with Room, side-effect navigation, Channel for one-time events
3. **Movie Browser** — Retrofit + Paging3 + MVI, feature-based folder structure
4. **Weather App** — multi-screen MVI + Hilt + StateFlow + error handling

---

> **Tip for Obsidian/Notion:** Tag this note with `#android #architecture #mvi #compose #kotlin`
