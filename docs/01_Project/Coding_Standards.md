# Achaari Brothers Android Application — Coding Standards & Guidelines

This document establishes the official development standards, patterns, and style guidelines for the **Achaari Brothers** Android codebase. Adhering to these conventions ensures consistency, readability, ease of onboarding, and maximum performance across the lifecycle of this premium production-grade application.

---

## 1. Naming Conventions

### 1.1 Kotlin & Source Code
*   **Classes, Interfaces, Sealed Classes, Objects:** Use **PascalCase** (e.g., `ProductDetailOverlay`, `CartRepository`, `AchaariViewModel`).
*   **Variables, Properties, Function Parameters:** Use **camelCase** (e.g., `productList`, `onTabSelected`, `selectedJarSize`).
*   **Functions (Standard):** Use **camelCase** beginning with a verb (e.g., `getCartItems()`, `updateAddress()`, `clearLoginError()`).
*   **Functions (Compose):** Use **PascalCase** and must be nouns or adjectives representing UI elements (e.g., `ProductCard`, `CartItemRow`).
*   **Constants, Enums:** Use **UPPER_SNAKE_CASE** (e.g., `MAX_RETRY_COUNT`, `AchaariTab.SHOP`).

### 1.2 Resource Files & IDs
*   **XML Layouts, Strings, Drawables, Colors:** Use **snake_case** exclusively.
    *   *Strings:* Prefixed with screen/feature name (e.g., `<string name="shop_search_placeholder">Search Pickles...</string>`).
    *   *Drawables:* Vector graphics must use the `ic_` prefix (e.g., `ic_shopping_cart.xml`, `ic_back_arrow.xml`).
*   **Compose TestTags:** Always use **snake_case** for layout identification to assist automated testing (e.g., `Modifier.testTag("submit_button")`).

---

## 2. Folder & Package Conventions

The package architecture preserves a strict, clean division between the **Data** (domain/persistence/networking) and **UI** (presentation) layers under the `com.example` namespace.

```
com.example/
│
├── data/
│   ├── api/          # Network API Interfaces, Request/Response payloads
│   ├── database/     # Room DB, Entity definitions, DAOs
│   ├── repository/   # Repository Interfaces & Concrete Implementations
│   └── Models.kt     # Shared immutable data models (Domain/Data contracts)
│
├── ui/
│   ├── components/   # Reusable UI widgets, visual elements, Drawables
│   ├── screens/      # Full-tab and contextual screen composables
│   ├── theme/        # Color, Type, Shape palettes and Theme mappings
│   └── AchaariViewModel.kt # Unified VM managing screen presentation states
│
└── MainActivity.kt   # System Entry Point & Application Activity
```

---

## 3. Jetpack Compose Conventions

To ensure optimal rendering performance and visual fidelity, all UI code must adhere to these standards:

### 3.1 Composable Function Declarations
*   **Modifiers:** Every layout composable should accept an optional `modifier: Modifier = Modifier` as its very first parameter with a default value.
*   **Positioning Modifiers:** The modifier parameter must be passed down to the outer-most parent layout container inside the composable.
*   **Parameter Order:** Place mandatory parameters first, followed by optional parameters, the `modifier`, and lastly, the lambda trailing composables.

```kotlin
@Composable
fun ProductCard(
    product: Product,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteToggle: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onProductClick(product) }
    ) {
        // Layout contents...
    }
}
```

### 3.2 State Hoisting & Statelessness
*   **Hoist State Upward:** Keep Composable widgets stateless. Pass state values down, and bubble UI events up via lambdas (e.g., `onIncrement: () -> Unit`).
*   **Never Pass ViewModel Down:** Composable widgets (excluding top-level screen containers) should never accept `ViewModel` parameters. Pass precise state classes or primitive parameters instead to preserve layout testing and previews.

### 3.3 Theme Adherence
*   **No Hardcoded Colors:** Never reference raw hexadecimal strings in individual composables. Always reference `MaterialTheme.colorScheme` tokens.
*   **No Hardcoded Font Sizes:** Reference `MaterialTheme.typography` styles. Use `.copy()` sparingly only for minor adjustments.

---

## 4. ViewModel Conventions

The ViewModel operates as the central mediator between domain repositories and the presentation layout, executing presenter logic asynchronously.

*   **Single-Source of UI State:** Maintain state via private `MutableStateFlow` structures, exposing them as read-only, lifecycle-aware `StateFlow` structures using the standard `asStateFlow()` mapping.
*   **Asynchronous Dispatching:** Always run coroutines within the unified `viewModelScope`. Avoid launching coroutines inside UI elements.
*   **Screen Actions:** Handle customer inputs and UI actions via explicit, simple, well-documented methods in the ViewModel.

```kotlin
class AchaariViewModel(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _cartUiState = MutableStateFlow<CartUiState>(CartUiState.Loading)
    val cartUiState: StateFlow<CartUiState> = _cartUiState.asStateFlow()

    fun loadCartItems() {
        viewModelScope.launch {
            cartRepository.getCartStream()
                .catch { exception -> _cartUiState.value = CartUiState.Error(exception.message) }
                .collect { items -> _cartUiState.value = CartUiState.Success(items) }
        }
    }
}
```

---

## 5. Repository & Domain Conventions

Repositories enforce a clean separation between database caching and network API lookups.

*   **Single Source of Truth:** The Repository exposes data dynamically, automatically updating local caches when online network pulls complete.
*   **Expose Reactive Streams:** Repositories must expose reactive Kotlin `Flow<T>` models for reading entities. This ensures the database pushes instant UI refreshes automatically.
*   **Threading Safety:** Heavy data mapping or database calls must run on `Dispatchers.IO` inside the repository to ensure they never block the main UI thread.

---

## 6. State Management (Unidirectional Data Flow)

The application strictly implements **Unidirectional Data Flow (UDF)**. State flows down, events flow up.

```
     ┌───────────────────────────────────────────────────┐
     │                      UI State                     │
     │   (Exposed by ViewModel, Rendered by Composables) │
     └─────────▲─────────────────────────────────────────┘
               │                                   │
               │ Updates                           │ User Actions
               │ State                             │ Triggers Event
               │                                   ▼
     ┌───────────────────────────────────────────────────┐
     │                     ViewModel                     │
     │     (Processes events, mutates mutable state)     │
     └───────────────────────────────────────────────────┘
```

*   **Sealed UI States:** For dynamic layouts (product loaders, checkouts), structure UI states using Kotlin sealed interfaces/classes to represent states safely:
    ```kotlin
    sealed interface CatalogUiState {
        object Loading : CatalogUiState
        data class Success(val products: List<Product>) : CatalogUiState
        data class Error(val message: String) : CatalogUiState
    }
    ```

---

## 7. Error Handling

*   **Fail-Safe Architecture:** The app must never crash from network timeouts, database discrepancies, or null values. Gracefully capture errors and represent them visually in the UI.
*   **Standard Result Wrappers:** Encapsulate repository operations in standard Kotlin `Result<T>` structures.
*   **Human-Readable Fallbacks:** Map technical error exceptions to friendly, actionable user messages (e.g., *"Connection lost. Check your internet connection and try again."* instead of *"java.net.UnknownHostException"*).

---

## 8. Logging Standards

*   **Production Blocker:** Raw, unfiltered `System.out.println()` or `Log.d()` statements are strictly forbidden. Use structured, wrapped log formats.
*   **Sensitive Data Security:** Never write customer passwords, delivery address coordinates, or payment token strings into system logs.
*   **Log Severity Guide:**
    *   `Log.d` / Debug: Internal engineering state transitions.
    *   `Log.i` / Info: Major life-cycle actions (e.g., checkout initialized).
    *   `Log.e` / Error: Critical operation issues accompanied by throwable stacks.

---

## 9. Code Comments & Documentation

*   **Write "Why", Not "What":** Write comments explaining the *intent* behind the logic, not merely repeating what the code physically states.
*   **KDoc for Public APIs:** Public repositories, key ViewModel states, and custom UI components must include standard KDoc headers.
*   **Cleanup Markers:** Use clear `#TODO:` blocks with descriptive details if a performance optimization or feature integration needs attention post-commit.

---

## 10. Git Commit Message Standards

We implement semantic commit structures to keep git histories perfectly clear, scannable, and searchable.

### Format
`<type>(<scope>): <short description>`

### Types
*   `feat`: A brand new feature or visual section (e.g., `feat(cart): implement Room local cache sync`).
*   `fix`: A visual layout correction or logic error fix (e.g., `fix(theme): fix text contrast inside dark dialogs`).
*   `docs`: Documentation adjustments only (e.g., `docs(readme): update build instructions`).
*   `style`: Formatting updates with no functional logic changes (e.g., spacing corrections).
*   `refactor`: Code restructurings that do not change features or add fixes (e.g., modularizing layouts).
*   `test`: Introducing test files or modifying test rules.
*   `chore`: Tool upgrades, dependency bumps, or script alterations.

---

## 11. Core Development Best Practices

1.  **Memory Leak Prevention:** Never pass Android `Context` or Activity instances down to ViewModels or singletons.
2.  **Optimize Recompositions:** Use `remember` for calculations inside composables. Utilize key parameters in lists (e.g., `LazyColumn(items = ..., key = { it.id })`) to prevent redundant recompositions.
3.  **No Dead-End Elements:** Interactive UI elements (buttons, edit links) must execute functional actions. If a backend system is pending integration, remove the layout trigger or provide an explicit mock notification.
4.  **Resource Extraction:** Extract customer-facing strings, dimensions, and visual assets into the corresponding system files under `res/` to facilitate localization and theme changes.
