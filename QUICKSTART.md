# Quick Start Guide

Get up and running with EV Route Planner in 5 minutes!

## Prerequisites Checklist

- ✅ Android Studio Hedgehog (2023.1.1) or later
- ✅ JDK 17 installed
- ✅ Android SDK (API 26+)
- ✅ Google Maps API Key

## 5-Minute Setup

### Step 1: Get Google Maps API Key (2 minutes)

1. Visit [Google Cloud Console](https://console.cloud.google.com/)
2. Create or select a project
3. Navigate to **APIs & Services** → **Credentials**
4. Click **Create Credentials** → **API Key**
5. Copy the API key

**Enable these APIs:**

- Maps SDK for Android
- Directions API

### Step 2: Clone and Configure (1 minute)

```bash
# Clone the repository
git clone https://github.com/yourusername/Android-EV-Route-Planner.git
cd Android-EV-Route-Planner

# Create local.properties file
echo "MAPS_API_KEY=your_actual_api_key_here" > local.properties
```

### Step 3: Build and Run (2 minutes)

**Option A: Command Line**

```bash
./gradlew installDebug
./gradlew test
```

**Option B: Android Studio**

1. Open project in Android Studio
2. Wait for Gradle sync
3. Click ▶️ Run button (or Shift + F10)

## First Use

### Testing Route Planning

1. **Launch the app** - Map loads with default location (San Francisco)
2. **Tap route icon** (top-right navigation button)
3. **Use quick destination** - Tap "LA" button
4. **Tap "Plan Route"**
5. **View results**:
   - Route displayed on map
   - Charging stops marked
   - Route summary card shown

### Exploring Features

#### View Charging Stations

- Tap **EV station icon** (top-right) to toggle station markers
- Tap any **station marker** to see details

#### Adjust Battery Level

- Tap **battery indicator** (bottom bar)
- Slide to adjust battery percentage
- Notice range updates automatically

#### View Station Details

- Tap a charging station marker
- Bottom sheet shows:
  - Real-time availability
  - Charging speed and connectors
  - Pricing and ratings
- Tap **Refresh** to update availability

## Sample Coordinates

Use these for testing:

| Location      | Coordinates        |
| ------------- | ------------------ |
| San Francisco | 37.7749, -122.4194 |
| Los Angeles   | 34.0522, -118.2437 |
| San Diego     | 32.7157, -117.1611 |
| Mountain View | 37.3861, -122.0839 |
| Fresno        | 36.7783, -119.4179 |

## Test Scenarios

### Scenario 1: Short Trip (No Charging)

```
Origin: San Francisco (37.7749, -122.4194)
Destination: Mountain View (37.3861, -122.0839)
Battery: 80%

Expected: Direct route, no charging stops
```

### Scenario 2: Long Trip (Requires Charging)

```
Origin: San Francisco (37.7749, -122.4194)
Destination: San Diego (32.7157, -117.1611)
Battery: 60%

Expected: Route with 1-2 charging stops
```

### Scenario 3: Low Battery Warning

```
Origin: San Francisco
Destination: Los Angeles
Battery: 20%

Expected: Multiple charging stops, detailed stop info
```

## Verify Installation

Run this checklist:

```bash
# ✅ Project builds successfully
./gradlew build

# ✅ Unit tests pass
./gradlew test

# ✅ App installs on device/emulator
./gradlew installDebug

# ✅ Map displays (requires API key)
# Launch app and verify map loads

# ✅ Mock data works
# Plan a route and verify charging stations appear
```

## Troubleshooting Quick Fixes

### Map Shows Blank Screen

```bash
# Verify API key in local.properties
cat local.properties | grep MAPS_API_KEY

# If missing, add it:
echo "MAPS_API_KEY=your_key" >> local.properties

# Rebuild
./gradlew clean build
```

### Build Fails

```bash
# Clean and rebuild
./gradlew clean
./gradlew build --refresh-dependencies

# Check Java version (must be 17)
java -version
```

### Tests Fail

```bash
# Run specific test
./gradlew test --tests "MapViewModelTest"

# Run with stack trace for debugging
./gradlew test --stacktrace
```

### Location Permission Denied

1. Open Android Settings
2. Apps → EV Route Planner
3. Permissions → Location → Allow

## Development Mode

### Enable Debug Logging

In `MapViewModel.kt`:

```kotlin
init {
    if (BuildConfig.DEBUG) {
        Log.d("MapViewModel", "ViewModel initialized")
    }
}
```

### Use Mock Data

The app uses mock APIs by default. To verify:

```kotlin
// Check MockChargingStationApi.kt
// Should see generateMockStations() creating test data
```

### Modify Mock Data

Edit `MockChargingStationApi.kt`:

```kotlin
private fun generateMockStations(): List<ChargingStationDto> {
    // Add your custom test stations here
    val myTestStation = ChargingStationDto(
        id = "custom_1",
        name = "My Test Station",
        // ... other properties
    )
}
```

## Next Steps

### Customize Vehicle

Edit `MainActivity.kt`:

```kotlin
// Change default vehicle
val viewModel: MapViewModel by viewModels {
    MapViewModelFactory(
        initialVehicle = VehicleProfiles.NISSAN_LEAF  // or CHEVY_BOLT
    )
}
```

### Add Real APIs

See [ARCHITECTURE.md](ARCHITECTURE.md#migration-path) for integrating real APIs:

- Open Charge Map
- Google Directions API
- ChargePoint API

## Support

**Issues?**

- Check [README.md](README.md#troubleshooting)
- Open [GitHub Issue](https://github.com/yourusername/Android-EV-Route-Planner/issues)

**Questions?**

- Review [ARCHITECTURE.md](ARCHITECTURE.md)

## Resources

- 📖 [Full Documentation](README.md)
- 🏗️ [Architecture Guide](ARCHITECTURE.md)

---

**Ready to build? Let's go! 🚗⚡**

```bash
./gradlew installDebug && adb shell am start -n com.ev.routeplanner/.MainActivity
```
