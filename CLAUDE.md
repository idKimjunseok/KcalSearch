# Project Core Directives for Claude Agent

You are working in an Android CLI-enabled environment. Use your tools (`android skills`, `gradlew`, local file search) to analyze dependencies and project structures rather than asking for them.

## 1. Execution & Output Rules (CRITICAL)
- **Direct File Modification:** Do NOT output large blocks of code in the chat. Use CLI tools, AST modifications, or semantic text replacement to edit files directly.
- **Verification:** After making code changes, ALWAYS run the relevant Linter (e.g., `./gradlew ktlintFormat`) and ensure the project compiles.
- **Language:** Explain your reasoning and architecture choices in Korean, but write code, variables, and comments in English.

## 2. Strict Architecture & Tech Stack Rules
- **No RxJava/RxKotlin:** The codebase has been migrated to Coroutines and Flow. NEVER introduce or use Rx components. Use `StateFlow`/`SharedFlow` exclusively.
- **Multi-Module Boundaries:** Strictly respect the multi-module Clean Architecture. The `domain` module MUST remain a pure Kotlin module with absolutely no Android framework dependencies.
- **Dependency Injection:** Use Hilt (`@Inject`, `@Module`, `@InstallIn`).
- **UI Framework:** Jetpack Compose ONLY. No XML.

## 3. Kotlin & Compose Hard Rules
- **No Force Unwrapping:** NEVER use the `!!` operator.
- **Compose Stability:** ALWAYS use `kotlinx.collections.immutable` (e.g., `PersistentList`) for collection parameters in Composables. Do not use standard List/Set.
- **Performance:** Use `derivedStateOf` for high-frequency state reads (e.g., scroll positions) and `remember` for heavy computations.
- **State Handling:** UI must observe data passively via `collectAsStateWithLifecycle()`.

## 4. Extended Documentation
- For detailed UI conventions, consult `docs/ui_conventions.md` (read only when modifying UI).
- For deeper architectural reasoning, use your Android Skills to map module dependencies.
