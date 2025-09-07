package com.ev.routeplanner.data.api

import com.google.android.gms.maps.model.LatLng

/**
 * API interface for Google Maps Directions API
 * Uses Google Maps Directions API for route calculation
 */
interface DirectionsApi {
    
    /**
     * Get directions between two points
     */
    suspend fun getDirections(
        origin: LatLng,
        destination: LatLng,
        waypoints: List<LatLng>? = null
    ): DirectionsResponse
}

/**
 * Response from Directions API
 */
data class DirectionsResponse(
    val routes: List<DirectionsRoute>,
    val status: String
)

data class DirectionsRoute(
    val legs: List<DirectionsLeg>,
    val overviewPolyline: DirectionsPolyline,
    val bounds: DirectionsBounds,
    val summary: String
)

data class DirectionsLeg(
    val distance: DirectionsDistance,
    val duration: DirectionsDuration,
    val startLocation: DirectionsLocation,
    val endLocation: DirectionsLocation,
    val steps: List<DirectionsStep>
)

data class DirectionsDistance(
    val text: String,
    val value: Long  // in meters
)

data class DirectionsDuration(
    val text: String,
    val value: Long  // in seconds
)

data class DirectionsLocation(
    val lat: Double,
    val lng: Double
)

data class DirectionsStep(
    val distance: DirectionsDistance,
    val duration: DirectionsDuration,
    val startLocation: DirectionsLocation,
    val endLocation: DirectionsLocation,
    val polyline: DirectionsPolyline,
    val htmlInstructions: String
)

data class DirectionsPolyline(
    val points: String
)

data class DirectionsBounds(
    val northeast: DirectionsLocation,
    val southwest: DirectionsLocation
)

