# EV Route Planner - Android Application

A sophisticated native Android application for EV-aware navigation, featuring real-time charging station availability and intelligent route planning with charging stops.

## 🚗 Features

- **EV-Optimized Route Planning**: Calculates routes considering vehicle range, battery level, and charging requirements
- **Real-Time Charging Station Data**: Displays nearby charging stations with live availability status
- **Smart Charging Stop Planning**: Automatically plans optimal charging stops along your route
- **Vehicle Profiles**: Pre-configured profiles for popular EVs (Tesla Model 3, Nissan Leaf, Chevy Bolt)
- **Interactive Map Interface**: Google Maps integration with custom markers and route visualization
- **Battery Management**: Real-time battery level tracking and range estimation
- **Detailed Station Information**: View connector types, charging speeds, pricing, and ratings

## 🏗️ Architecture

This application follows **Clean Architecture** principles with **MVVM (Model-View-ViewModel)** pattern:

### Architecture Layers

```
┌─────────────────────────────────────────┐
│         Presentation Layer              │
│  (Jetpack Compose UI + ViewModels)      │
├─────────────────────────────────────────┤
│         Domain Layer                    │
│  (Models, Use Cases, Business Logic)    │
├─────────────────────────────────────────┤
│         Data Layer                      │
│  (Repositories, API, Data Sources)      │
└─────────────────────────────────────────┘
```

### Key Components

#### 1. **Data Layer** (`data/`)

- **Models**: Domain models for `ChargingStation`, `Route`, `VehicleInfo`
- **Repository**: `ChargingStationRepository`, `RouteRepository`
- **API Interfaces**: `ChargingStationApi`, `DirectionsApi`
- **Mock Implementations**: Development/testing implementations

#### 2. **Presentation Layer** (`ui/`)

- **ViewModels**: `MapViewModel` with StateFlow for reactive state management
- **Compose UI**: Declarative UI components
  - `MapScreen`: Main map interface
  - `StationDetailsSheet`: Charging station details
  - `RoutePlannerDialog`: Route planning interface
  - `VehicleInfoBar`: Battery and vehicle status display

#### 3. **State Management**

- **StateFlow**: For reactive state updates
- **Flow**: For data streams from repositories
- **LiveData**: Compatible with existing Android ecosystem

## 🛠️ Technology Stack

| Category     | Technology                  |
| ------------ | --------------------------- |
| Language     | Kotlin 1.9.20               |
| UI Framework | Jetpack Compose             |
| Architecture | MVVM + Repository Pattern   |
| Maps         | Google Maps SDK for Android |
| Async        | Kotlin Coroutines + Flow    |
| DI (future)  | Hilt/Dagger                 |
| Testing      | JUnit 4, Mockito, Turbine   |
| Build        | Gradle (Kotlin DSL)         |

## 📦 Dependencies

### Core Dependencies

```kotlin
// Jetpack Compose
implementation("androidx.compose:compose-bom:2023.10.01")
implementation("androidx.compose.material3:material3")

// ViewModel & LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")

// Google Maps
implementation("com.google.maps.android:maps-compose:4.3.0")
implementation("com.google.android.gms:play-services-maps:18.2.0")

// Retrofit (for production APIs)
implementation("com.squareup.retrofit2:retrofit:2.9.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

## 🚀 Setup Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with minimum API level 26 (Android 8.0)
- Google Maps API Key

### Step 1: Clone the Repository

```bash
git clone https://github.com/yourusername/Android-EV-Route-Planner.git
cd Android-EV-Route-Planner
```

### Step 2: Obtain Google Maps API Key

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable **Maps SDK for Android** and **Directions API**
4. Create credentials (API Key)
5. Restrict the API key to Android apps with your package name

### Step 3: Configure API Key

Add your Google Maps API key to `local.properties`:

```properties
MAPS_API_KEY=your_google_maps_api_key_here
```

**Important**: Never commit `local.properties` to version control!

### Step 4: Build the Project

```bash
./gradlew clean build
```

Or in Android Studio:

- **Build** → **Rebuild Project**

### Step 5: Run the Application

```bash
./gradlew installDebug
```

Or in Android Studio:

- Click **Run** button (Shift + F10)
- Select your device/emulator

## 📱 Usage Guide

### Planning a Route

1. **Open the app** - You'll see the main map screen
2. **Tap the route icon** (top-right) to open route planner
3. **Enter destination coordinates** or use quick destination buttons
4. **Tap "Plan Route"** - The app will:
   - Calculate the optimal route
   - Determine if charging stops are needed
   - Show charging stations along the route
   - Display estimated charging times

### Viewing Charging Stations

- **Toggle charging stations** using the EV station icon (top-right)
- **Tap a marker** to view station details:
  - Real-time availability
  - Charging speeds and connector types
  - Pricing information
  - User ratings

### Managing Vehicle Settings

- **Tap the battery indicator** (bottom bar) to:
  - Adjust current battery level
  - View current range
  - See vehicle information

### Understanding Route Summary

When a route is planned, you'll see:

- **Total distance** and **estimated time**
- **Number of charging stops** required
- **Charging stop details**: Station name, charging time, battery levels
- **Total energy required** for the trip

## 🧪 Testing

### Run Unit Tests

```bash
./gradlew test
```

### Test Coverage

The project includes comprehensive unit tests for:

- **ViewModels**: Testing state management and business logic
- **Repositories**: Testing data layer with mocked APIs
- **Models**: Testing calculations and transformations

Example test execution:

```bash
# Run all tests
./gradlew testDebugUnitTest

# Run specific test class
./gradlew testDebugUnitTest --tests "MapViewModelTest"

# Generate coverage report
./gradlew testDebugUnitTest jacocoTestReport
```

## 📁 Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/ev/routeplanner/
│   │   │   ├── data/
│   │   │   │   ├── api/           # API interfaces
│   │   │   │   ├── model/         # Domain models
│   │   │   │   └── repository/    # Repository implementations
│   │   │   ├── ui/
│   │   │   │   ├── components/    # Compose UI components
│   │   │   │   ├── theme/         # Material theme
│   │   │   │   └── viewmodel/     # ViewModels
│   │   │   └── MainActivity.kt
│   │   ├── res/                   # Android resources
│   │   └── AndroidManifest.xml
│   └── test/
│       └── java/com/ev/routeplanner/  # Unit tests
├── build.gradle.kts
└── proguard-rules.pro
```

## 🔌 API Integration

### Current Implementation

The app currently uses **mock APIs** for development and testing:

- `MockChargingStationApi`: Generates realistic test data
- `MockDirectionsApi`: Simulates route calculations

### Production Integration

To integrate with real APIs:

#### 1. Google Directions API

Replace `MockDirectionsApi` with Retrofit implementation:

```kotlin
interface DirectionsApiService {
    @GET("directions/json")
    suspend fun getDirections(
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("key") apiKey: String
    ): DirectionsResponse
}
```

#### 2. Charging Station APIs

Popular EV charging APIs:

- **Open Charge Map** (Free, open source)
- **PlugShare API** (Community data)
- **Electrify America API** (Proprietary)
- **ChargePoint API** (Requires partnership)

Example Retrofit integration:

```kotlin
interface ChargingStationApiService {
    @GET("stations")
    suspend fun searchNearby(
        @Query("latitude") lat: Double,
        @Query("longitude") lng: Double,
        @Query("distance") distanceKm: Double
    ): List<ChargingStationDto>
}
```

## 🎨 Customization

### Adding New Vehicle Profiles

Add to `VehicleProfiles` object in `VehicleInfo.kt`:

```kotlin
val MY_CUSTOM_EV = VehicleInfo(
    batteryCapacityKwh = 75.0,
    currentBatteryPercent = 80.0,
    rangeKm = 450.0,
    efficiencyKwhPer100Km = 16.7,
    supportedConnectors = listOf(ConnectorType.CCS, ConnectorType.TYPE_2),
    maxChargingPowerKw = 150.0,
    make = "CustomBrand",
    model = "Model X"
)
```

### Customizing Theme

Modify `Theme.kt` to change colors:

```kotlin
private val EVGreen = Color(0xFF4CAF50)  // Primary color
private val EVBlue = Color(0xFF2196F3)   // Secondary color
```

## 🐛 Troubleshooting

### Common Issues

#### 1. Map Not Displaying

- **Cause**: Invalid or missing API key
- **Solution**: Verify `MAPS_API_KEY` in `local.properties`
- Enable Maps SDK for Android in Google Cloud Console

#### 2. Location Permission Denied

- **Cause**: User denied location permissions
- **Solution**: App will show permission request dialog
- Manually grant in Settings → Apps → EV Route Planner → Permissions

#### 3. Build Errors

```bash
# Clean and rebuild
./gradlew clean
./gradlew build --refresh-dependencies
```

#### 4. Test Failures

- Ensure you're using JDK 17
- Update Android Gradle Plugin if needed
- Check for version conflicts in dependencies

## 🔒 Security & Privacy

- **API Keys**: Never commit API keys to version control
- **Location Data**: Only accessed with user permission
- **Data Storage**: Currently no persistent storage (future enhancement)
- **Network Security**: Use HTTPS for all API calls in production

## 📈 Future Enhancements

### Planned Features

- [ ] **Persistent Storage**: Room database for offline caching
- [ ] **User Preferences**: Save favorite stations and vehicle settings
- [ ] **Trip History**: Track past routes and charging sessions
- [ ] **Real-time Traffic**: Integrate traffic data for accurate ETAs
- [ ] **Multi-stop Routes**: Support for multiple waypoints
- [ ] **Charging Cost Calculator**: Estimate trip costs
- [ ] **Social Features**: Share routes with other users
- [ ] **Weather Integration**: Consider weather impact on range

### Technical Improvements

- [ ] Dependency Injection with Hilt
- [ ] CI/CD pipeline setup
- [ ] Instrumentation tests with Espresso
- [ ] Performance monitoring with Firebase
- [ ] Crashlytics integration
- [ ] Modular architecture with feature modules
