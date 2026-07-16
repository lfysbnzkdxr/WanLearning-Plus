# AGENTS.md

This file provides guidance to Lingma (lingma.aliyun.com) when working with code in this repository.

## Build & Test Commands

```powershell
# Debug build
.\gradlew assembleDebug

# Release build (R8 enabled)
.\gradlew assembleRelease

# Run all unit tests
.\gradlew test

# Run a single module's unit tests
.\gradlew :feature:home:testDebugUnitTest

# Run instrumented tests (requires device/emulator)
.\gradlew connectedAndroidTest

# Clean build
.\gradlew clean
```

Environment: JDK 17 (Android Studio built-in JDK), Android SDK 34, minSdk 26.

## Architecture Overview

This is a multi-module Android app built with **Kotlin + Jetpack Compose + Hilt**, following **MVVM + Repository Pattern**. It consumes the [WanAndroid](https://www.wanandroid.com/) open API.

### Module Layers

```
app/          → Shell: single Activity + NavHost, aggregates all modules
core/         → Shared infrastructure, no feature logic
  :common     → Constants, TokenManager (DataStore), extensions, UiState<T>
  :model      → Data classes (DTOs/entities): Article, Banner, ApiResponse, etc.
  :network    → Retrofit API + OkHttp interceptors + Hilt DI
  :database   → Room DB + DAO (search history)
  :ui         → Shared Compose components + theme
  :testing    → MainDispatcherRule + re-exports test deps (JUnit4, MockK, Turbine)
feature/      → Independent feature modules, never depend on each other
  :home, :project, :wechat, :mine, :search, :article
```

**Dependency rule**: `feature` modules depend on `core` modules only. `app` aggregates everything. Feature modules are siblings, never import each other.

### Feature Module Internal Structure

Each feature module follows a consistent 3-package layout:

```
feature/xxx/src/main/java/.../feature/xxx/
├── data/         → Repository (@Singleton, @Inject constructor(api: WanAndroidApi))
├── navigation/   → NavGraphBuilder extension function (e.g. homeScreen())
└── ui/           → Screen composable + ViewModel (@HiltViewModel)
```

### Key Patterns

**Navigation**: Each feature exposes a `NavGraphBuilder.xxxScreen()` extension. The `app` module's `AppNavigation.kt` calls these to build the NavHost. Route constants live in `core:common` `Constants` object. The `Screen` object in `app` re-exports them for convenience.

**State management**: `UiState<T>` sealed interface in `core:common` with four states: `Loading`, `Success<T>`, `Error`, `Empty`. ViewModels hold a `MutableStateFlow<XxxUiState>` and expose it as `StateFlow`. UI collects via `collectAsStateWithLifecycle()`.

**Repository pattern**: Repositories return `Result<T>` via `runCatching { ... }`, checking `ApiResponse.errorCode == 0` and unwrapping `data`. No interface — the concrete class is injected directly.

**DI**: Hilt throughout. `@HiltViewModel` + `@Inject constructor` for ViewModels. `@Singleton` + `@Inject constructor` for Repositories. Network/Database modules provide their dependencies via Hilt `@Module` in their respective `di/` packages.

**Network**: Retrofit + Kotlinx Serialization (via `retrofit2-kotlinx-serialization-converter`). `AuthInterceptor` handles token injection with in-memory cache. `CacheInterceptor` caches GET responses for 60s, skips non-cacheable endpoints. `HttpLoggingInterceptor` is debug-only.

**Testing**: Unit tests use `MainDispatcherRule` (from `core:testing`) to set `Dispatchers.setMain(UnconfinedTestDispatcher())`. MockK for mocking, Turbine for Flow assertion. Tests live in `feature/xxx/src/test/` (unit) and `core/database/src/androidTest/` (instrumented DAO tests).

### Version Catalog

All dependency versions and coordinates are centralized in `gradle/libs.versions.toml`. Add new dependencies there first, then reference via `libs.xxx` in module `build.gradle.kts` files.

### Repository Mirrors

The project uses Chinese mirrors for faster dependency resolution:
- Alibaba Cloud Maven mirrors for `mavenCentral()` and `google()`
- Tencent Cloud mirror for Gradle distribution

These are configured in `settings.gradle.kts`.
