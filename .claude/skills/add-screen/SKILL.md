---
name: add-screen
description: Use when adding a new screen or feature to the Employee Profile Management KMP app. Covers the exact steps: navigation route, NavGraph entry, ViewModel with UiState, Compose screen, Koin registration, UseCase, and app design-system (colors/icons/typography) usage.
---

# Skill: add-screen

Use when adding a new screen to the Employee Profile Management KMP app.

## Input
User describes: screen name, what data it shows, navigation route, any backend API needed.

## Exact Steps

### 1. Route — `core/navigation/Screen.kt`
```kotlin
sealed class Screen(val route: String) {
    // Add:
    object FooScreen : Screen("foo_screen")
    // With args:
    object FooDetail : Screen("foo_detail/{fooId}") {
        fun createRoute(fooId: String) = "foo_detail/$fooId"
    }
}
```

### 2. NavGraph — `core/navigation/NavGraph.kt`
```kotlin
composable(Screen.FooScreen.route) {
    FooScreen(onNavigateBack = { navController.popBackStack() })
}
```

### 3. ViewModel — `ui/screens/foo/FooViewModel.kt`
```kotlin
class FooViewModel(private val useCase: GetFooUseCase) : ViewModel() {
    private val _state = MutableStateFlow<UiState<FooData>>(UiState.Idle)  // ← ALWAYS Idle
    val state = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                _state.value = UiState.Success(useCase())
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load")
            }
        }
    }
}
```

### 4. Screen — `ui/screens/foo/FooScreen.kt`
```kotlin
@Composable
fun FooScreen(onNavigateBack: () -> Unit) {
    val vm: FooViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { vm.load() }

    Scaffold(topBar = { TopAppBar(title = { Text("Foo") }) }) { padding ->
        when (val s = state) {
            is UiState.Idle, is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> FooContent(s.data, Modifier.padding(padding))
            is UiState.Error -> {
                Text(s.message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
```

### 5. Register ViewModel — `di/AppModule.kt`
```kotlin
viewModel { FooViewModel(get()) }
```

### 6. UseCase (if needed) — `domain/usecase/foo/GetFooUseCase.kt`
```kotlin
class GetFooUseCase(private val repo: FooRepository) {
    suspend operator fun invoke(): FooData = repo.getFoo()
}
```

### 7. Register UseCase — `di/DomainModule.kt`
```kotlin
factory { GetFooUseCase(get()) }
```

## Rules
- Initial state: ALWAYS `UiState.Idle` — never `UiState.Loading`
- `when(state)` MUST handle all 4 cases: `Idle`, `Loading`, `Success`, `Error`
- ViewModels inject via `koinViewModel()` in Composables
- State collected via `collectAsStateWithLifecycle()` (not `collectAsState()`)
- Navigation: `LaunchedEffect(state) { if (state is UiState.Success) onSuccess() }`
- NO logic in Composables — all in ViewModel

## Design System Reference

All new screens MUST use the app design system. **Source of truth:** the attached design files (`colors_and_type.css`, `screens.css`, `icons.jsx`, `primitives.jsx`).

### Colors — use `MaterialTheme.appColors`
```kotlin
val colors = MaterialTheme.appColors
// Surface hierarchy:  colors.surface2, colors.surfaceElev
// Text hierarchy:     colors.text, colors.text2, colors.text3
// Accent:             colors.accent, colors.accentSoft, colors.accentGlow
// Semantic:           colors.warm (streaks), colors.cool (calm), colors.mind (focus)
// Borders/shadow:     colors.border, colors.borderStrong, colors.shadow
```

### Icons — use `AppIcons`
```kotlin
import com.silentdev.employeeprofilemanagement.core.designsystem.icons.AppIcons

Icon(imageVector = AppIcons.Check, contentDescription = null,
     tint = MaterialTheme.appColors.accent)
// Full catalogue: Brand, Home, Chart, Spark, User, Plus, Check, Arrow, Back, Close,
// More, Bell, Settings, Lock, Crown, Search, Calendar, Flame, Target, Shield, Share,
// Star, Moon, Sun, Drop, Leaf, Book, Run, Brain, Dumbbell, Coffee, Pen, Heart, Code, Music, Yoga
```

### Typography — auto-applied via `EmployeeProfileTheme`
- Display/Headline: InstrumentSerif (negative letter-spacing)
- Body/Title: Manrope
- Label/Mono: JetBrainsMono

### Theme accessor
```kotlin
// Standard M3 colors
MaterialTheme.colorScheme.primary        // = accent
MaterialTheme.colorScheme.onSurface      // = main text
// Extended app tokens
MaterialTheme.appColors.warm           // streaks / fire
```
