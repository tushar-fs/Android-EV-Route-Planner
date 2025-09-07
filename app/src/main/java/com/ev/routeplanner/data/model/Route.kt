package com.ev.routeplanner.data.model

import com.google.android.gms.maps.model.LatLng

/**
 * Data model representing a route with EV-specific information
 */
data class Route(
    val waypoints: List<LatLng>,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val chargingStops: List<ChargingStop>,
    val totalEnergyRequired: Double,
    val polyline: String? = null
)

/**
 * Represents a planned charging stop along the route
 */
data class ChargingStop(
    val station: ChargingStation,
    val arrivalBatteryPercent: Double,
    val requiredChargePercent: Double,
    val estimatedChargingTimeMinutes: Int,
    val sequenceNumber: Int
)

/**
 * Route request parameters
 */
data class RouteRequest(
    val origin: LatLng,
    val destination: LatLng,
    val vehicleInfo: VehicleInfo,
    val preferFastCharging: Boolean = true,
    val minimumBatteryPercent: Double = 20.0
)

/**
 * Result wrapper for route calculation
 */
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

