package com.ev.routeplanner.data.api

import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Mock implementation of DirectionsApi for development
 * In production, use Google Maps Directions API via Retrofit
 */
class MockDirectionsApi : DirectionsApi {
    
    override suspend fun getDirections(
        origin: LatLng,
        destination: LatLng,
        waypoints: List<LatLng>?
    ): DirectionsResponse {
        delay(500) // Simulate network delay
        
        // Calculate straight-line distance
        val distance = calculateDistance(
            origin.latitude, origin.longitude,
            destination.latitude, destination.longitude
        )
        
        // Estimate duration (assuming 100 km/h average)
        val durationSeconds = (distance / 100.0 * 3600).toLong()
        
        // Generate intermediate points
        val steps = generateSteps(origin, destination, 10)
        
        return DirectionsResponse(
            routes = listOf(
                DirectionsRoute(
                    legs = listOf(
                        DirectionsLeg(
                            distance = DirectionsDistance(
                                text = "${String.format("%.1f", distance)} km",
                                value = (distance * 1000).toLong()
                            ),
                            duration = DirectionsDuration(
                                text = formatDuration(durationSeconds),
                                value = durationSeconds
                            ),
                            startLocation = DirectionsLocation(
                                lat = origin.latitude,
                                lng = origin.longitude
                            ),
                            endLocation = DirectionsLocation(
                                lat = destination.latitude,
                                lng = destination.longitude
                            ),
                            steps = steps
                        )
                    ),
                    overviewPolyline = DirectionsPolyline(
                        points = encodePolyline(listOf(origin, destination))
                    ),
                    bounds = DirectionsBounds(
                        northeast = DirectionsLocation(
                            lat = maxOf(origin.latitude, destination.latitude),
                            lng = maxOf(origin.longitude, destination.longitude)
                        ),
                        southwest = DirectionsLocation(
                            lat = minOf(origin.latitude, destination.latitude),
                            lng = minOf(origin.longitude, destination.longitude)
                        )
                    ),
                    summary = "Route via major highways"
                )
            ),
            status = "OK"
        )
    }
    
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // km
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadius * c
    }
    
    private fun formatDuration(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        
        return if (hours > 0) {
            "$hours hours $minutes mins"
        } else {
            "$minutes mins"
        }
    }
    
    private fun generateSteps(
        start: LatLng,
        end: LatLng,
        numSteps: Int
    ): List<DirectionsStep> {
        val steps = mutableListOf<DirectionsStep>()
        val totalDistance = calculateDistance(
            start.latitude, start.longitude,
            end.latitude, end.longitude
        )
        
        for (i in 0 until numSteps) {
            val fraction = (i + 1).toDouble() / numSteps
            val prevFraction = i.toDouble() / numSteps
            
            val stepStart = interpolate(start, end, prevFraction)
            val stepEnd = interpolate(start, end, fraction)
            
            val stepDistance = totalDistance / numSteps
            val stepDuration = (stepDistance / 100.0 * 3600).toLong()
            
            steps.add(
                DirectionsStep(
                    distance = DirectionsDistance(
                        text = "${String.format("%.1f", stepDistance)} km",
                        value = (stepDistance * 1000).toLong()
                    ),
                    duration = DirectionsDuration(
                        text = "${stepDuration / 60} mins",
                        value = stepDuration
                    ),
                    startLocation = DirectionsLocation(
                        lat = stepStart.latitude,
                        lng = stepStart.longitude
                    ),
                    endLocation = DirectionsLocation(
                        lat = stepEnd.latitude,
                        lng = stepEnd.longitude
                    ),
                    polyline = DirectionsPolyline(
                        points = encodePolyline(listOf(stepStart, stepEnd))
                    ),
                    htmlInstructions = "Continue on route"
                )
            )
        }
        
        return steps
    }
    
    private fun interpolate(start: LatLng, end: LatLng, fraction: Double): LatLng {
        val lat = start.latitude + (end.latitude - start.latitude) * fraction
        val lng = start.longitude + (end.longitude - start.longitude) * fraction
        return LatLng(lat, lng)
    }
    
    private fun encodePolyline(points: List<LatLng>): String {
        // Simplified polyline encoding (not actual Google encoding)
        return points.joinToString("|") { "${it.latitude},${it.longitude}" }
    }
}

