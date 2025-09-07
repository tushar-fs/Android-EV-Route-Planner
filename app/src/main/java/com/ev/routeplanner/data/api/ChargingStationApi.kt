package com.ev.routeplanner.data.api

import com.google.android.gms.maps.model.LatLng

/**
 * API interface for fetching charging station data
 * In a real implementation, this would use Retrofit to call actual APIs
 * like Open Charge Map, PlugShare, or proprietary APIs
 */
interface ChargingStationApi {
    
    /**
     * Search for charging stations near a location
     */
    suspend fun searchNearby(
        location: LatLng,
        radiusKm: Double,
        minPowerKw: Double? = null,
        connectorTypes: List<String>? = null
    ): List<ChargingStationDto>
    
    /**
     * Get charging stations along a route
     */
    suspend fun getStationsAlongRoute(
        waypoints: List<LatLng>,
        corridorWidthKm: Double = 5.0
    ): List<ChargingStationDto>
    
    /**
     * Get real-time availability for a specific station
     */
    suspend fun getStationAvailability(stationId: String): StationAvailabilityDto
}

/**
 * Data Transfer Object for charging station from API
 */
data class ChargingStationDto(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val availabilityStatus: String,
    val connectorTypes: List<String>,
    val powerKw: Double,
    val pricePerKwh: Double?,
    val rating: Double?,
    val totalChargers: Int,
    val availableChargers: Int,
    val operatorName: String
)

/**
 * Data Transfer Object for station availability
 */
data class StationAvailabilityDto(
    val stationId: String,
    val availableChargers: Int,
    val totalChargers: Int,
    val lastUpdated: Long,
    val estimatedWaitMinutes: Int?
)

