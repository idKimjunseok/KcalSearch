# Project Core Directives for Agents

You are working in a CLI/IDE agent environment. Do NOT ask about the tech stack; infer it directly from `build.gradle.kts` (Compose, Coroutines, Hilt, Paging3, Room).

## 1. Execution & Output (CRITICAL)
- **Modify In-Place:** Do NOT output full files or long code blocks in the chat. Edit the local files directly using your tools.
- **Verification:** After making changes, ALWAYS run the relevant Linter (e.g., `./gradlew ktlintFormat`) and check for build errors.
- **Language:** Explain your reasoning in Korean, but write code, variables, and comments in English.

## 2. Architecture & Kotlin Hard Rules
- **No RxJava/RxKotlin:** The codebase uses Coroutines and Flow. NEVER use Rx components. Use `StateFlow`/`SharedFlow` exclusively.
- **Domain Purity:** The `domain` module MUST NOT contain Android framework dependencies.
- **No `!!`:** NEVER force unwrap nullable types.
- **UI State Handling:** UI must observe data passively via `collectAsStateWithLifecycle()`.

## 3. Jetpack Compose Performance Rules
- **Immutable Collections:** ALWAYS use `kotlinx.collections.immutable` (e.g., `PersistentList`) for Composable parameters. Do not use standard List/Set.
- **Heavy Computations:** Use `derivedStateOf` for high-frequency state reads and `remember` for expensive operations.
- **Lazy Lists:** ALWAYS provide a unique `key` parameter to `items` or `item`.

## 4. Extended Context
- For specific UI design system conventions or complex architectural reasoning, search the `docs/` directory or analyze the codebase directly before generating code.
