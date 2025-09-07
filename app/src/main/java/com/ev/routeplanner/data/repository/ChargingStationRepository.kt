package com.ev.routeplanner.data.repository

import com.ev.routeplanner.data.api.ChargingStationApi
import com.ev.routeplanner.data.api.ChargingStationDto
import com.ev.routeplanner.data.model.AvailabilityStatus
import com.ev.routeplanner.data.model.ChargingStation
import com.ev.routeplanner.data.model.ConnectorType
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository for charging station data
 * Follows the repository pattern for clean architecture
 */
class ChargingStationRepository(
    private val api: ChargingStationApi
) {
    
    /**
     * Search for charging stations near a location
     * Returns a Flow for reactive updates
     */
    fun searchNearby(
        location: LatLng,
        radiusKm: Double,
        minPowerKw: Double? = null,
        connectorTypes: List<ConnectorType>? = null
    ): Flow<Result<List<ChargingStation>>> = flow {
        try {
            val connectorStrings = connectorTypes?.map { it.name }
            val stations = api.searchNearby(location, radiusKm, minPowerKw, connectorStrings)
            val mapped = stations.map { it.toDomain() }
            emit(Result.success(mapped))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * Get charging stations along a route
     */
    fun getStationsAlongRoute(
        waypoints: List<LatLng>,
        corridorWidthKm: Double = 5.0
    ): Flow<Result<List<ChargingStation>>> = flow {
        try {
            val stations = api.getStationsAlongRoute(waypoints, corridorWidthKm)
            val mapped = stations.map { it.toDomain() }
            emit(Result.success(mapped))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * Get real-time availability for a station
     */
    suspend fun refreshStationAvailability(stationId: String): Result<Int> {
        return try {
            val availability = api.getStationAvailability(stationId)
            Result.success(availability.availableChargers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Extension function to convert DTO to domain model
 */
private fun ChargingStationDto.toDomain(): ChargingStation {
    return ChargingStation(
        id = id,
        name = name,
        location = LatLng(latitude, longitude),
        address = address,
        availabilityStatus = parseAvailabilityStatus(availabilityStatus),
        connectorTypes = connectorTypes.mapNotNull { parseConnectorType(it) },
        powerKw = powerKw,
        pricePerKwh = pricePerKwh,
        rating = rating,
        totalChargers = totalChargers,
        availableChargers = availableChargers,
        operatorName = operatorName
    )
}

private fun parseAvailabilityStatus(status: String): AvailabilityStatus {
    return when (status.uppercase()) {
        "AVAILABLE" -> AvailabilityStatus.AVAILABLE
        "OCCUPIED" -> AvailabilityStatus.OCCUPIED
        "OUT_OF_SERVICE" -> AvailabilityStatus.OUT_OF_SERVICE
        else -> AvailabilityStatus.UNKNOWN
    }
}

private fun parseConnectorType(type: String): ConnectorType? {
    return try {
        ConnectorType.valueOf(type.uppercase())
    } catch (e: IllegalArgumentException) {
        null
    }
}

