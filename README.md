# Product Catalog App

A modern Android application that displays a catalog of products with a complete shopping cart and checkout flow. The app features a product list screen with dynamic quantity management, real-time total calculation, sorting, and a checkout success popup.

It is built with a focus on modern Android development practices, utilizing **Clean Architecture**, **Multi-Module MVI**, **Jetpack Compose**, and industry-standard dependency injection.

## Architecture

The project follows **Clean Architecture** principles and is **modularized by feature** (vertical slicing) combined with layered modules for core functionalities:

- `:app` — The main application entry point. Holds `@HiltAndroidApp`, `MainActivity`, and wires the feature module.
- `:feature:product` — Contains the **UI (Presentation)**, **Domain**, and **Data** layers specific to the product catalog feature.
- `:core:network` — Handles all API communication, network configuration, and raw DTOs.

The presentation layer implements the **MVI (Model-View-Intent)** pattern integrated with Jetpack Compose State Management and Kotlin Flows to handle UI state predictably and enforce strict **Unidirectional Data Flow (UDF)**.

```
ProductCatalog/
├── app/                             → Entry point only
│   ├── ProductCatalogApplication.kt → @HiltAndroidApp
│   └── MainActivity.kt              → @AndroidEntryPoint, routes to ProductListRoute
│
├── feature/
│   └── product/                     → Product feature module
│       ├── data/
│       │   ├── mapper/              → DTO → Domain model mappers
│       │   └── repository/          → ProductRepositoryImpl (uses Result<T>)
│       ├── di/
│       │   └── ProductModule.kt     → Hilt binding: ProductRepository
│       ├── domain/
│       │   ├── model/               → ProductDomainModel, ProductListDomainModel
│       │   ├── repository/          → ProductRepository interface
│       │   ├── SortOrder.kt         → Enum: DEFAULT / HIGHEST_PRICE / LOWEST_PRICE / NAME
│       │   └── GetProductListUseCase.kt
│       └── ui/
│           ├── ProductIntent.kt     → MVI: all user intents (sealed interface)
│           ├── ProductUiState.kt    → MVI: UI state (sealed: Loading/Success/Error)
│           ├── ProductViewModel.kt  → @HiltViewModel, onIntent(ProductIntent) handler
│           ├── components/          → Stateless UI components
│           │   ├── Header.kt        → Sticky top bar (red, product count)
│           │   ├── Loader.kt        → Centered spinner + "Loading Product Data"
│           │   ├── ProductItem.kt   → Product row with Coil image + +/− counter
│           │   ├── SortMenu.kt      → Dropdown: Default / Highest / Lowest / Name
│           │   ├── Footer.kt        → Sticky bottom: total, Checkout, Reset buttons
│           │   └── Popup.kt         → Checkout success dialog with item breakdown
│           └── screen/
│               ├── ProductListRoute → Stateful: collects StateFlow, holds ViewModel
│               └── ProductListScreen→ Stateless: receives uiState + onIntent lambda
│
└── core/
    └── network/                     → Shared networking module
        ├── api/                     → ProductApiService (Retrofit interface)
        ├── di/                      → NetworkModule: OkHttp, Retrofit, Chucker
        └── model/                   → @Serializable DTOs: ProductResponse, ProductListResponse
```

### MVI — Unidirectional Data Flow

```
User Action  →  ProductIntent  →  ProductViewModel.onIntent()  →  ProductUiState  →  Composable
```

All user interactions are expressed as a sealed `ProductIntent`:

```kotlin
sealed interface ProductIntent {
    data class IncreaseQuantity(val productId: Int) : ProductIntent
    data class DecreaseQuantity(val productId: Int) : ProductIntent
    data class Sort(val order: SortOrder)           : ProductIntent
    data object ToggleSortMenu                      : ProductIntent
    data object Checkout                            : ProductIntent
    data object ClosePopupAndReset                  : ProductIntent
    data object Reset                               : ProductIntent
}
```

A single `StateFlow<ProductUiState>` holds the entire observable UI state, emitted from `ProductViewModel` and collected by `ProductListRoute`.

### Stateful vs. Stateless Components

| Component | Type | Role |
|---|---|---|
| `ProductListRoute` | **Stateful** | Collects `StateFlow`, holds `ViewModel`, passes state down |
| `ProductListScreen` | **Stateless** | Receives `uiState` + `onIntent` lambda — no ViewModel reference |
| All UI components (`Header`, `Loader`, `Footer`, etc.) | **Stateless** | Pure rendering — only what they receive as parameters |

> This separation makes every component independently previewable and unit-testable without an Android runtime.

---

## ⚙️ Tech Stack & Libraries

- **Language**: [Kotlin](https://kotlinlang.org/) (v2.0.21)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material 3 for building native UI declaratively.
- **Architecture**: Multi-Module Clean Architecture with **MVI** presentation pattern.
- **Asynchrony**: [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [StateFlow](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-state-flow/) for async programming and reactive UI state.
- **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/) (v2.58) with [KSP](https://github.com/google/ksp) for compile-time safe DI.
- **Networking**:
  - [Retrofit 2](https://square.github.io/retrofit/) for declarative REST API consumption.
  - [OkHttp 4](https://square.github.io/okhttp/) for the underlying HTTP client and logging interceptor.
  - [Chucker](https://github.com/ChuckerTeam/chucker) for on-device network request inspection (debug only).
- **JSON Serialization**: [Kotlinx Serialization](https://kotlinlang.org/docs/serialization.html) for fast, type-safe JSON parsing.
- **Image Loading**: [Coil Compose](https://coil-kt.github.io/coil/compose/) for async image loading with Compose integration.
- **Build System**: Gradle KTS + [Version Catalog](https://docs.gradle.org/current/userguide/version_catalogs.html) (`libs.versions.toml`).

---

## Key Features

- **Product List**: Browse a full product catalog fetched from the remote API with a loading indicator during the request.
- **Quantity Management**: Per-product +/− counters that respect individual stock limits; live total price calculation.
- **Sorting**: Sort the product list by **Highest Price**, **Lowest Price**, or **Name** (alphabetical). Sort menu auto-closes on any interaction.
- **Checkout Flow**: Checkout button activates when total > 0. A popup displays all purchased items with subtotals and the grand total.
- **Reset**: Clears all selected quantities and total in a single tap.
- **Network Inspection**: Chucker is integrated for debug builds — check the notification tray to inspect all HTTP traffic.

---

## Module Dependency Graph

```
:app
 └── :feature:product
       └── :core:network
```

- `:core:network` — owns all network infrastructure: `OkHttpClient`, `Retrofit`, `Chucker`, raw DTOs.
- `:feature:product` — owns the complete product feature: data/domain/ui layers. Consumes `:core:network`.
- `:app` — thin shell. Owns only the Android entry points and wires everything via Hilt.

---

## API

**Base URL:** `https://dummyjson.com/`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/products?limit=100` | Fetch full product catalog |

---

## Getting Started

### Prerequisites
- **Android Studio** Ladybug (2024.2.1) or newer
- **JDK 11** or higher
- Android device or emulator (API 24+)
- Active internet connection (fetches live data from `dummyjson.com`)

### Building the Project

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd ProductCatalog
   ```

2. Open the project in **Android Studio** (File → Open → select the `ProductCatalog` folder).

3. Wait for **Gradle sync** to complete — dependencies are downloaded automatically.

4. Run the app:
   - Select a connected device or emulator
   - Click **Run ▶** or press `Shift+F10`

> **Chucker** is integrated for debug builds. Open the Chucker notification to inspect all HTTP requests and responses directly on-device.

---

## License

MIT License
