package com.ev.routeplanner.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ev.routeplanner.data.model.*
import com.ev.routeplanner.data.repository.ChargingStationRepository
import com.ev.routeplanner.data.repository.RouteRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the main map screen
 * Manages route planning, charging station data, and map state
 */
class MapViewModel(
    private val routeRepository: RouteRepository,
    private val chargingStationRepository: ChargingStationRepository
) : ViewModel() {
    
    // UI State using StateFlow for reactive updates
    private val _uiState = MutableStateFlow<MapUiState>(MapUiState.Initial)
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()
    
    // Current route state
    private val _currentRoute = MutableStateFlow<Route?>(null)
    val currentRoute: StateFlow<Route?> = _currentRoute.asStateFlow()
    
    // Nearby charging stations
    private val _nearbyStations = MutableStateFlow<List<ChargingStation>>(emptyList())
    val nearbyStations: StateFlow<List<ChargingStation>> = _nearbyStations.asStateFlow()
    
    // Selected station for details
    private val _selectedStation = MutableStateFlow<ChargingStation?>(null)
    val selectedStation: StateFlow<ChargingStation?> = _selectedStation.asStateFlow()
    
    // Vehicle information
    private val _vehicleInfo = MutableStateFlow(VehicleProfiles.TESLA_MODEL_3_LR)
    val vehicleInfo: StateFlow<VehicleInfo> = _vehicleInfo.asStateFlow()
    
    // Map camera position
    private val _cameraPosition = MutableStateFlow<LatLng?>(null)
    val cameraPosition: StateFlow<LatLng?> = _cameraPosition.asStateFlow()
    
    /**
     * Plan a route with EV charging stops
     */
    fun planRoute(origin: LatLng, destination: LatLng) {
        viewModelScope.launch {
            _uiState.value = MapUiState.Loading
            
            val request = RouteRequest(
                origin = origin,
                destination = destination,
                vehicleInfo = _vehicleInfo.value,
                preferFastCharging = true,
                minimumBatteryPercent = 20.0
            )
            
            routeRepository.calculateRoute(request).collect { result ->
                when (result) {
                    is RouteResult.Success -> {
                        _currentRoute.value = result.route
                        _uiState.value = MapUiState.RouteCalculated(result.route)
                        
                        // Update camera to show route
                        _cameraPosition.value = origin
                    }
                    is RouteResult.Error -> {
                        _uiState.value = MapUiState.Error(result.message)
                    }
                }
            }
        }
    }
    
    /**
     * Search for nearby charging stations
     */
    fun searchNearbyStations(location: LatLng, radiusKm: Double = 50.0) {
        viewModelScope.launch {
            chargingStationRepository.searchNearby(
                location = location,
                radiusKm = radiusKm,
                minPowerKw = 50.0  // Only show fast chargers
            ).collect { result ->
                result.onSuccess { stations ->
                    _nearbyStations.value = stations
                }.onFailure { error ->
                    _uiState.value = MapUiState.Error(
                        error.message ?: "Failed to load charging stations"
                    )
                }
            }
        }
    }
    
    /**
     * Select a charging station to view details
     */
    fun selectStation(station: ChargingStation?) {
        _selectedStation.value = station
    }
    
    /**
     * Update vehicle information
     */
    fun updateVehicleInfo(vehicleInfo: VehicleInfo) {
        _vehicleInfo.value = vehicleInfo
        
        // Recalculate route if one exists
        _currentRoute.value?.let { route ->
            val origin = route.waypoints.firstOrNull()
            val destination = route.waypoints.lastOrNull()
            
            if (origin != null && destination != null) {
                planRoute(origin, destination)
            }
        }
    }
    
    /**
     * Refresh availability for a specific station
     */
    fun refreshStationAvailability(stationId: String) {
        viewModelScope.launch {
            chargingStationRepository.refreshStationAvailability(stationId)
                .onSuccess { availableChargers ->
                    // Update the station in the list
                    _nearbyStations.value = _nearbyStations.value.map { station ->
                        if (station.id == stationId) {
                            station.copy(availableChargers = availableChargers)
                        } else {
                            station
                        }
                    }
                    
                    // Update selected station if it matches
                    _selectedStation.value?.let { selected ->
                        if (selected.id == stationId) {
                            _selectedStation.value = selected.copy(
                                availableChargers = availableChargers
                            )
                        }
                    }
                }
        }
    }
    
    /**
     * Clear current route
     */
    fun clearRoute() {
        _currentRoute.value = null
        _uiState.value = MapUiState.Initial
    }
    
    /**
     * Update battery level
     */
    fun updateBatteryLevel(percent: Double) {
        _vehicleInfo.value = _vehicleInfo.value.copy(
            currentBatteryPercent = percent.coerceIn(0.0, 100.0)
        )
    }
}

/**
 * Sealed class representing different UI states
 */
sealed class MapUiState {
    object Initial : MapUiState()
    object Loading : MapUiState()
    data class RouteCalculated(val route: Route) : MapUiState()
    data class Error(val message: String) : MapUiState()
}

