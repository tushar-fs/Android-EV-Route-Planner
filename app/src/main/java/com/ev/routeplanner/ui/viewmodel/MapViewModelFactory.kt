package com.ev.routeplanner.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ev.routeplanner.data.api.MockChargingStationApi
import com.ev.routeplanner.data.api.MockDirectionsApi
import com.ev.routeplanner.data.repository.ChargingStationRepository
import com.ev.routeplanner.data.repository.RouteRepository

/**
 * Factory for creating MapViewModel with dependencies
 * In a real app, this would be replaced with dependency injection (e.g., Hilt)
 */
class MapViewModelFactory : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MapViewModel::class.java)) {
            // Create dependencies
            val chargingStationApi = MockChargingStationApi()
            val directionsApi = MockDirectionsApi()
            
            val chargingStationRepository = ChargingStationRepository(chargingStationApi)
            val routeRepository = RouteRepository(directionsApi, chargingStationRepository)
            
            return MapViewModel(routeRepository, chargingStationRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

