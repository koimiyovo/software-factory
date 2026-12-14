---
name: android-architecture
description: Where Android code goes in a factory app (screens, ViewModels, UI state, Hilt modules, Room, WorkManager, notifications) and how each layer is tested. Use when adding or changing a screen, a ViewModel, a background job, a database table or any Android adapter.
---

# Android architecture

The `hexagonal-architecture` and `domain-driven-design` skills still decide what goes in `domain` and `application`. This skill places the Android side.

## Modules

| Module | Holds | Android? |
|---|---|---|
| `domain` | model, `port.primary` use cases, `port.secondary` ports | no: plain Kotlin, `kotlinx.coroutines` allowed |
| `application` | one `XxxService` per `XxxUseCase` | no |
| `infrastructure-ui` | screens, ViewModels, UI state, theme, UI strings | Android library, Compose, Hilt |
| `infrastructure-system` | Android system services: `AndroidAppIdentitySource`, `SystemClock`, WorkManager workers and schedulers, notifiers | Android library, Hilt allowed |
| `infrastructure-persistence` | Room database, DAOs, entities, `RoomXxxRepository` adapters | Android library, created by the first ticket that stores data |
| `main` | `Application` (`@HiltAndroidApp`), `MainActivity` (`@AndroidEntryPoint`), manifest, launcher icon, app name, Hilt modules | Android application |

An `infrastructure-*` module never depends on `application` or on another `infrastructure-*` module. A new adapter module copies the Gradle file of `infrastructure-system` and is added to `settings.gradle.kts` and to `main`'s dependencies.

## A screen

For a screen `ProductList`, in `infrastructure-ui/.../productlist/`:

- `ProductListUiState`: an immutable data class (or a sealed interface for loading, content and error) with display values: strings and numbers are fine here, the value-object rule is for `domain`.
- `ProductListViewModel`: `@HiltViewModel` with an `@Inject constructor` taking use case interfaces (never services, never repositories). It exposes `val uiState: StateFlow<ProductListUiState>` and one function per user action (`onAddClicked()`). Read a `Flow` from a use case with `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`; launch commands in `viewModelScope`. A domain exception becomes an error state with a string resource, never a crash.
- `ProductListScreen.kt`: `ProductListRoute(viewModel, modifier)` collects the state with `collectAsStateWithLifecycle()` and calls the stateless `ProductListScreen(uiState, onAddClicked, modifier)`, followed by one private `@Preview` per meaningful state. Event lambdas are named `onXxx`, after the state and before `modifier`.
- Texts in `infrastructure-ui/src/main/res/values/strings.xml`.

Navigation: once the app has a second screen, add Navigation 3 (`androidx.navigation3`) in `infrastructure-ui` with one `@Serializable` key per screen, and get each ViewModel with `hiltViewModel()` from the entry. `MainActivity` then shows the navigation host instead of a single route.

## Wiring with Hilt

- Services carry no annotation. `main/.../di/UseCaseModule.kt` provides each use case: `@Provides fun addProduct(repository: ProductRepository, clock: Clock): AddProductUseCase { return AddProductService(repository, clock) }`.
- Adapters are provided in `main/.../di/AdapterModule.kt` (`@Singleton` when they hold a resource: the Room database, a client).
- A WorkManager worker is `@HiltWorker` with `@AssistedInject` in `infrastructure-system`; `main`'s `Application` then implements `Configuration.Provider` with the `HiltWorkerFactory`, and the manifest removes the default WorkManager initializer.

## Tests

| What | Where | How |
|---|---|---|
| value objects, entities | `domain` | JUnit, plain JVM |
| services | `application` | JUnit with fakes of the secondary ports |
| ViewModels | `infrastructure-ui` | JUnit with fakes of the use cases (`fun interface` lambdas); with coroutines, `runTest` and `Dispatchers.setMain(UnconfinedTestDispatcher())` in a JUnit extension |
| screens | `infrastructure-ui` | Robolectric: `@RunWith(AndroidJUnit4::class)` and `runComposeUiTest` (`androidx.compose.ui.test.v2`), find nodes by text from the resources |
| Room repositories | `infrastructure-persistence` | Robolectric with an in-memory database |
| the wiring | `main` | Robolectric: `runAndroidComposeUiTest<MainActivity>` with the real Hilt graph |

JUnit (latest) runs everything; Robolectric and Compose tests are JUnit 4 tests run by the JUnit Vintage engine, still in Given-When-Then form. No emulator in CI: an instrumented test (`androidTest`) is never required.
