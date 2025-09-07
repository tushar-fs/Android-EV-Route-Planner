package com.ev.routeplanner.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ev.routeplanner.data.model.ChargingStation
import com.ev.routeplanner.data.model.Route
import com.ev.routeplanner.ui.viewmodel.MapUiState
import com.ev.routeplanner.ui.viewmodel.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

/**
 * Main map screen component with Compose Maps integration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val nearbyStations by viewModel.nearbyStations.collectAsStateWithLifecycle()
    val selectedStation by viewModel.selectedStation.collectAsStateWithLifecycle()
    val vehicleInfo by viewModel.vehicleInfo.collectAsStateWithLifecycle()
    
    // Map state
    val defaultLocation = LatLng(37.7749, -122.4194) // San Francisco
    var showStations by remember { mutableStateOf(true) }
    var showRoutePlanner by remember { mutableStateOf(false) }
    var hasLocationPermission by remember { mutableStateOf(false) }
    
    // Camera position state
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 10f)
    }
    
    // Location permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (hasLocationPermission) {
            viewModel.searchNearbyStations(defaultLocation)
        }
    }
    
    // Request permissions on first composition
    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EV Route Planner") },
                actions = {
                    IconButton(onClick = { showRoutePlanner = !showRoutePlanner }) {
                        Icon(Icons.Default.Directions, "Plan Route")
                    }
                    IconButton(onClick = { showStations = !showStations }) {
                        Icon(Icons.Default.EvStation, "Toggle Stations")
                    }
                }
            )
        },
        bottomBar = {
            VehicleInfoBar(
                vehicleInfo = vehicleInfo,
                onBatteryChange = { viewModel.updateBatteryLevel(it) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Google Map
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = hasLocationPermission
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = true
                )
            ) {
                // Show charging stations
                if (showStations) {
                    nearbyStations.forEach { station ->
                        ChargingStationMarker(
                            station = station,
                            onClick = { viewModel.selectStation(station) }
                        )
                    }
                }
                
                // Show route
                currentRoute?.let { route ->
                    RoutePolyline(route)
                    
                    // Show charging stops
                    route.chargingStops.forEach { stop ->
                        ChargingStopMarker(
                            station = stop.station,
                            sequenceNumber = stop.sequenceNumber,
                            onClick = { viewModel.selectStation(stop.station) }
                        )
                    }
                }
            }
            
            // Loading indicator
            if (uiState is MapUiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            // Error message
            if (uiState is MapUiState.Error) {
                ErrorSnackbar(
                    message = (uiState as MapUiState.Error).message,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
            
            // Route planner dialog
            if (showRoutePlanner) {
                RoutePlannerDialog(
                    currentLocation = cameraPositionState.position.target,
                    onDismiss = { showRoutePlanner = false },
                    onPlanRoute = { origin, destination ->
                        viewModel.planRoute(origin, destination)
                        showRoutePlanner = false
                    }
                )
            }
            
            // Station details bottom sheet
            selectedStation?.let { station ->
                StationDetailsSheet(
                    station = station,
                    onDismiss = { viewModel.selectStation(null) },
                    onRefresh = { viewModel.refreshStationAvailability(station.id) }
                )
            }
            
            // Route summary card
            currentRoute?.let { route ->
                RouteSummaryCard(
                    route = route,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    onClear = { viewModel.clearRoute() }
                )
            }
        }
    }
}

/**
 * Charging station marker on map
 */
@Composable
fun ChargingStationMarker(
    station: ChargingStation,
    onClick: () -> Unit
) {
    Marker(
        state = MarkerState(position = station.location),
        title = station.name,
        snippet = "${station.availableChargers}/${station.totalChargers} available",
        onClick = {
            onClick()
            true
        }
    )
}

/**
 * Charging stop marker (for planned stops on route)
 */
@Composable
fun ChargingStopMarker(
    station: ChargingStation,
    sequenceNumber: Int,
    onClick: () -> Unit
) {
    Marker(
        state = MarkerState(position = station.location),
        title = "Stop #$sequenceNumber: ${station.name}",
        snippet = "Charging stop",
        onClick = {
            onClick()
            true
        }
    )
}

/**
 * Route polyline on map
 */
@Composable
fun RoutePolyline(route: Route) {
    Polyline(
        points = route.waypoints,
        color = MaterialTheme.colorScheme.primary,
        width = 10f
    )
}

/**
 * Error snackbar
 */
@Composable
fun ErrorSnackbar(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

