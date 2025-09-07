# Architecture Documentation

## Overview

The EV Route Planner follows **Clean Architecture** principles combined with **MVVM (Model-View-ViewModel)** pattern, ensuring separation of concerns, testability, and maintainability.

## Architecture Layers

### 1. Presentation Layer (UI)

**Location**: `ui/` package

**Components**:

- **Jetpack Compose UI**: Declarative, reactive UI components
- **ViewModels**: State management and business logic coordination
- **State Management**: StateFlow and Flow for reactive updates

**Key Classes**:

```kotlin
MapViewModel              // Main screen ViewModel
  ├─ MapUiState          // Sealed class for UI states
  ├─ StateFlow<Route?>   // Current route state
  └─ StateFlow<List<ChargingStation>>  // Stations state

MapScreen                 // Main Compose screen
StationDetailsSheet       // Station details bottom sheet
RoutePlannerDialog        // Route planning dialog
VehicleInfoBar           // Battery status display
```

**Responsibilities**:

- Render UI based on state
- Handle user interactions
- Display data from ViewModels
- Navigation (future enhancement)

### 2. Domain Layer

**Location**: `data/model/` package

**Components**:

- **Domain Models**: Pure business logic entities
- **Business Logic**: Calculations, validations, transformations

**Key Models**:

```kotlin
ChargingStation          // Charging station entity
  └─ AvailabilityStatus  // Enum: AVAILABLE, OCCUPIED, etc.
  └─ ConnectorType       // Enum: CCS, CHAdeMO, etc.

Route                    // Route with waypoints and stops
  └─ ChargingStop        // Planned charging stop

VehicleInfo              // EV vehicle information
  └─ getCurrentRangeKm() // Calculate current range
  └─ estimateChargingTime() // Estimate charging duration

RouteRequest             // Route planning request
RouteResult              // Sealed class: Success or Error
```

**Responsibilities**:

- Define business entities
- Business logic calculations
- Data transformations
- Validation rules

### 3. Data Layer

**Location**: `data/` package

**Components**:

- **Repositories**: Abstract data sources
- **API Interfaces**: Define external API contracts
- **Data Sources**: Mock/Real implementations

**Key Classes**:

```kotlin
// Repositories
ChargingStationRepository
  └─ searchNearby(): Flow<Result<List<ChargingStation>>>
  └─ getStationsAlongRoute(): Flow<Result<List<ChargingStation>>>

RouteRepository
  └─ calculateRoute(): Flow<RouteResult>

// API Interfaces
ChargingStationApi
DirectionsApi

// Mock Implementations (for development)
MockChargingStationApi
MockDirectionsApi
```

**Responsibilities**:

- Abstract data access
- Handle API calls
- Data caching (future)
- Error handling
- Data mapping (DTO to Domain)

## Data Flow

### Route Planning Flow

```
User Interaction (MapScreen)
  ↓
ViewModel.planRoute()
  ↓
RouteRepository.calculateRoute()
  ↓
DirectionsApi.getDirections()
  ↓
ChargingStationRepository.getStationsAlongRoute()
  ↓
Route Planning Algorithm
  ↓
Flow<RouteResult>
  ↓
StateFlow<MapUiState>
  ↓
UI Recomposition
```

### Station Search Flow

```
User Action (Search Nearby)
  ↓
ViewModel.searchNearbyStations()
  ↓
ChargingStationRepository.searchNearby()
  ↓
ChargingStationApi.searchNearby()
  ↓
Flow<Result<List<ChargingStation>>>
  ↓
StateFlow<List<ChargingStation>>
  ↓
UI Updates (Markers on Map)
```

## State Management

### ViewModel State Pattern

```kotlin
sealed class MapUiState {
    object Initial : MapUiState()
    object Loading : MapUiState()
    data class RouteCalculated(val route: Route) : MapUiState()
    data class Error(val message: String) : MapUiState()
}
```

**Benefits**:

- Type-safe state representation
- Exhaustive when expressions
- Clear state transitions
- Easy to test

### Reactive Updates with Flow

```kotlin
// In Repository
fun searchNearby(...): Flow<Result<List<ChargingStation>>> = flow {
    try {
        val stations = api.searchNearby(...)
        emit(Result.success(stations))
    } catch (e: Exception) {
        emit(Result.failure(e))
    }
}

// In ViewModel
viewModelScope.launch {
    repository.searchNearby(...).collect { result ->
        result.onSuccess { stations ->
            _nearbyStations.value = stations
        }
    }
}

// In Compose UI
val stations by viewModel.nearbyStations.collectAsStateWithLifecycle()
```

## Dependency Management

### Current: Manual Factory Pattern

```kotlin
class MapViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = MockChargingStationApi()
        val repository = ChargingStationRepository(api)
        return MapViewModel(routeRepository, chargingStationRepository) as T
    }
}
```

### Future: Hilt Dependency Injection

```kotlin
@HiltViewModel
class MapViewModel @Inject constructor(
    private val routeRepository: RouteRepository,
    private val chargingStationRepository: ChargingStationRepository
) : ViewModel()

@Module
@InstallIn(ViewModelComponent::class)
object RepositoryModule {
    @Provides
    fun provideRouteRepository(...): RouteRepository = ...
}
```

## Testing Strategy

### Unit Tests

**ViewModels**:

```kotlin
@Test
fun `planRoute should emit Loading then Success`() = runTest {
    // Given
    val testRoute = Route(...)
    whenever(repository.calculateRoute(...)).thenReturn(
        flow { emit(RouteResult.Success(testRoute)) }
    )

    // When
    viewModel.planRoute(origin, destination)
    testDispatcher.scheduler.advanceUntilIdle()

    // Then
    assertIs<MapUiState.RouteCalculated>(viewModel.uiState.value)
}
```

**Repositories**:

```kotlin
@Test
fun `searchNearby should return mapped stations`() = runTest {
    // Given
    whenever(api.searchNearby(...)).thenReturn(listOf(stationDto))

    // When
    val result = repository.searchNearby(...).first()

    // Then
    assertTrue(result.isSuccess)
    assertEquals(1, result.getOrNull()?.size)
}
```

### Integration Tests (Future)

- Test ViewModel + Repository integration
- Test UI navigation flows
- Test data persistence

### UI Tests (Future)

```kotlin
@Test
fun testRoutePlanningFlow() {
    composeTestRule.setContent { MapScreen(viewModel) }

    composeTestRule.onNodeWithText("Plan Route").performClick()
    composeTestRule.onNodeWithText("Destination").performTextInput("34.0522,-118.2437")
    composeTestRule.onNodeWithText("Plan Route").performClick()

    composeTestRule.onNodeWithText("Route Summary").assertIsDisplayed()
}
```

## Design Patterns

### 1. Repository Pattern

- **Purpose**: Abstract data sources
- **Implementation**: `ChargingStationRepository`, `RouteRepository`
- **Benefits**: Testability, flexibility, separation of concerns

### 2. Observer Pattern

- **Purpose**: Reactive state updates
- **Implementation**: StateFlow, Flow, collectAsState
- **Benefits**: Automatic UI updates, lifecycle-aware

### 3. Factory Pattern

- **Purpose**: Create ViewModels with dependencies
- **Implementation**: `MapViewModelFactory`
- **Benefits**: Dependency injection, testability

### 4. Sealed Classes for State

- **Purpose**: Type-safe state representation
- **Implementation**: `MapUiState`, `RouteResult`
- **Benefits**: Exhaustive when, compile-time safety

### 5. Strategy Pattern (Implicit)

- **Purpose**: Different route calculation strategies
- **Implementation**: Route planning algorithm
- **Benefits**: Extensibility for different routing strategies

## Error Handling

### Result Wrapper Pattern

```kotlin
sealed class RouteResult {
    data class Success(val route: Route) : RouteResult()
    data class Error(val message: String, val code: ErrorCode) : RouteResult()
}

enum class ErrorCode {
    NO_ROUTE_FOUND,
    INSUFFICIENT_RANGE,
    NO_CHARGING_STATIONS,
    NETWORK_ERROR,
    INVALID_REQUEST
}
```

### Flow Error Handling

```kotlin
fun searchNearby(...): Flow<Result<List<ChargingStation>>> = flow {
    try {
        val data = api.searchNearby(...)
        emit(Result.success(data))
    } catch (e: Exception) {
        emit(Result.failure(e))
    }
}
```

## Threading Model

### Coroutines and Dispatchers

```kotlin
viewModelScope.launch {                    // Main dispatcher
    _uiState.value = MapUiState.Loading

    withContext(Dispatchers.IO) {          // IO dispatcher
        api.searchNearby(...)
    }

    _nearbyStations.value = stations       // Back to Main
}
```

**Dispatchers Used**:

- `Main`: UI updates, ViewModel operations
- `IO`: Network calls, database operations
- `Default`: CPU-intensive calculations

## Performance Considerations

### 1. State Management

- Use `StateFlow` for state (single value)
- Use `SharedFlow` for events (multiple collectors)
- Use `collectAsStateWithLifecycle()` in Compose

### 2. Lazy Loading

- Paginate charging station results (future)
- Load station details on demand

### 3. Caching

- Cache API responses (future with Room)
- Memory cache for frequently accessed data

### 4. Map Optimization

- Cluster markers when zoomed out (future)
- Load stations only in visible region

## Scalability

### Modular Architecture (Future)

```
app/
├── feature-map/
├── feature-stations/
├── feature-routing/
├── core-data/
├── core-ui/
└── core-common/
```

### Multi-Module Benefits

- Faster build times
- Better separation of concerns
- Reusable components
- Team scalability

## Security Considerations

1. **API Key Protection**: Use BuildConfig, never hardcode
2. **Network Security**: HTTPS only in production
3. **Input Validation**: Validate coordinates, parameters
4. **Permission Handling**: Runtime permission requests
5. **Data Privacy**: Don't store sensitive user data

## Migration Path

### From Mock to Production APIs

1. Create Retrofit service interfaces
2. Implement real API data sources
3. Update dependency injection
4. Add API key management
5. Handle rate limiting
6. Add retry logic
7. Implement offline caching

### Example Migration

```kotlin
// Before (Mock)
class MockChargingStationApi : ChargingStationApi {
    override suspend fun searchNearby(...) = mockData
}

// After (Production)
@Singleton
class RetrofitChargingStationApi @Inject constructor(
    private val service: ChargingStationService
) : ChargingStationApi {
    override suspend fun searchNearby(...) =
        service.searchNearby(...).map { it.toDomain() }
}
```

## Conclusion

This architecture provides:

- ✅ Clear separation of concerns
- ✅ High testability
- ✅ Reactive UI updates
- ✅ Scalable structure
- ✅ Maintainable codebase
- ✅ Production-ready foundation

Future enhancements can be added without major refactoring due to the modular, clean architecture design.
