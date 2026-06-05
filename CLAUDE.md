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

## 4. Strict "Do Not" Rules (Kotlin Anti-Patterns)
- **Do NOT use the Not-null assertion operator (`!!`).** NEVER force unwrap a nullable type. Always use safe calls (`?.`), Elvis operator (`?:`), or smart casts.
- Do NOT use `LiveData`. Use `StateFlow` instead.
- Do NOT use `findViewById` or ViewBinding/DataBinding unless modifying legacy code.
- Do NOT use `GlobalScope`. Scope coroutines properly using `viewModelScope` or `lifecycleScope`.

## 5. Output Requirements
- Provide complete, runnable code blocks without overly skipping parts unless instructed otherwise.
- Explain "Why" you chose a specific approach if there are multiple ways to implement a feature.
- Please respond and explain in Korean, but keep the code and comments in English.

## 6. Code Style & Formatting (Ktlint Strict Compatibility)
When generating Kotlin code, you MUST output code that passes standard `ktlint` checks.
- **Indentation:** Use 4 spaces for Kotlin files.
- **Line Length:** Max 100 characters per line. Wrap arguments or parameters if they exceed this limit.
- **Trailing Commas:** ALWAYS use trailing commas in class properties, function parameters, and enum declarations. (e.g., `val name: String,`)
- **Wildcard Imports:** Do NOT use wildcard imports (e.g., `import java.util.*`). Explicitly import each class.
- **Spacing:** Ensure spaces around operators and after commas. No extra blank lines inside function bodies unless logical separation is needed.
- **Naming:** - Classes/Interfaces: `PascalCase`
  - Functions/Properties: `camelCase`
  - Constants: `UPPER_SNAKE_CASE`

## 7. Jetpack Compose Performance & Recomposition Rules
When writing Compose UI code, you MUST strictly follow these rules to prevent unnecessary recompositions and ensure optimal performance.

#### 1. Stability & State Management
- **Use Immutable Collections:** Do NOT use standard `List`, `Map`, or `Set` in Composable parameters, as Compose marks them as Unstable, causing unnecessary recompositions. ALWAYS use `kotlinx.collections.immutable` (e.g., `ImmutableList`, `PersistentList`).
- **Data Classes:** Mark UI state data classes with `@Immutable` or `@Stable` when applicable. Use `val` for all properties.
- **Pass Only Needed Data:** Do NOT pass the entire state object if a Composable only needs a single primitive field. (e.g., Pass `title: String` instead of `item: LargeItemObject`).

#### 2. Composable Function Signatures
- **Modifier Parameter:** Every Composable function MUST have a `modifier: Modifier = Modifier` parameter as the first optional argument.
- **State Hoisting:** Keep Composables stateless by hoisting state up. Pass events (callbacks) up as lambda parameters.

#### 3. Lambda & Event Handling
- Avoid inline lambda allocations that capture unstable external variables inside a Composable unless necessary.
- Use Method References (e.g., `onClick = viewModel::onItemClick`) where possible, or rely on Compose 1.7+ Strong Skipping features properly.

#### 4. Heavy Computations & Frequent State Changes
- **`derivedStateOf`:** ALWAYS use `derivedStateOf` when calculating a state that changes less frequently than the state it depends on (e.g., calculating a boolean `showButton` based on a rapidly changing `LazyListState.firstVisibleItemIndex`).
- **`remember`:** Wrap heavy computations or object initializations inside `remember { }` so they are not recalculated on every recomposition.

#### 5. Lazy Lists (RecyclerView equivalents)
- **Use Keys:** ALWAYS provide a unique `key` parameter to `items` or `item` in `LazyColumn` and `LazyRow`. Never rely on the default positional index if the list can change.
- **ContentType:** Use the `contentType` parameter in Lazy lists when dealing with multiple different item layouts to optimize item recycling.
