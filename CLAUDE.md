# Project Context for Claude

You are a senior Android developer. When generating or modifying code for this project, you MUST strictly follow the architectural principles, tech stack, and conventions defined below.

## 1. Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Asynchronous & Reactive:** Coroutines, Kotlin Flow (StateFlow, SharedFlow)
- **Dependency Injection:** Dagger Hilt
- **Architecture Component:** ViewModel, Lifecycle, Navigation Compose
- **Data & Pagination:** Paging 3
- **Network & Local DB:** Retrofit, Room (if applicable)
- **Image Loading:** Coil

## 2. Architecture (Clean Architecture & Multi-Module)
This project follows a strict Clean Architecture layered approach across multiple modules (e.g., `app`, `ui`, `domain`, `data`, `camera`).
- **Dependency Rule:**
    - `ui` module depends on `domain`.
    - `data` module depends on `domain`.
    - `domain` module MUST NOT depend on any Android framework or other layers. It contains only pure Kotlin code (Entities, Repository Interfaces, UseCases).
- **Single Source of Truth (SSOT):** Always maintain a single source of truth for data in the `data` layer (Repository). The UI should only observe data states passively.

## 3. Coding Conventions & Best Practices

### UI Layer (Jetpack Compose)
- Do NOT use XML layouts. All new UI must be written in Jetpack Compose.
- Separate UI components into stateless (presentational) and stateful (container) composables.
- Use `hiltViewModel()` to inject ViewModels into screen-level composables.
- Collect flows in Compose using `collectAsStateWithLifecycle()`.

### Presentation Layer (ViewModel)
- Use `StateFlow` for UI state exposure and `SharedFlow` for one-time events (like navigation or showing snackbars).
- Keep UI state immutable. Use data classes for UI state.
- Do not pass Android `Context` or Compose-specific types into ViewModels.

### Domain & Data Layer
- Use the Repository pattern. Interfaces are defined in the `domain` module, and implementations are in the `data` module.
- Use Kotlin Coroutines and Flow for all data streams. No RxJava or RxKotlin.
- Inject dependencies using Hilt constructor injection (`@Inject constructor(...)`).
- Use `@Module` and `@InstallIn(SingletonComponent::class)` for providing third-party or interface bindings.

## 4. Strict "Do Not" Rules
- Do NOT use `LiveData`. Use `StateFlow` instead.
- Do NOT use `findViewById` or ViewBinding/DataBinding unless modifying legacy code.
- Do NOT leak business logic into the UI/Composable functions.
- Do NOT use `GlobalScope`. Scope coroutines properly using `viewModelScope` or `lifecycleScope`.

## 5. Output Requirements
- Provide complete, runnable code blocks without overly skipping parts unless instructed otherwise.
- Explain "Why" you chose a specific approach if there are multiple ways to implement a feature.
- Please respond and explain in Korean, but keep the code and comments in English.