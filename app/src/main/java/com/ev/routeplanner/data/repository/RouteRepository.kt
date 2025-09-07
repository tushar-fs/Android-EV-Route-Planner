package com.ev.routeplanner.data.repository

import com.ev.routeplanner.data.api.DirectionsApi
import com.ev.routeplanner.data.model.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.min

/**
 * Repository for route planning with EV-specific logic
 */
class RouteRepository(
    private val directionsApi: DirectionsApi,
    private val chargingStationRepository: ChargingStationRepository
) {
    
    /**
     * Calculate an EV-optimized route with charging stops
     */
    fun calculateRoute(request: RouteRequest): Flow<RouteResult> = flow {
        try {
            // Get base route from Directions API
            val directionsResponse = directionsApi.getDirections(
                origin = request.origin,
                destination = request.destination
            )
            
            if (directionsResponse.routes.isEmpty()) {
                emit(RouteResult.Error("No route found", ErrorCode.NO_ROUTE_FOUND))
                return@flow
            }
            
            val primaryRoute = directionsResponse.routes[0]
            val routeDistance = primaryRoute.legs.sumOf { it.distance.value }.toDouble()
            val routeDuration = primaryRoute.legs.sumOf { it.duration.value }
            
            // Extract waypoints from route
            val waypoints = extractWaypoints(primaryRoute)
            
            // Calculate if charging stops are needed
            val currentRange = request.vehicleInfo.getCurrentRangeKm()
            val routeDistanceKm = routeDistance / 1000.0
            
            if (routeDistanceKm <= currentRange) {
                // No charging needed
                emit(RouteResult.Success(
                    Route(
                        waypoints = waypoints,
                        distanceMeters = routeDistance,
                        durationSeconds = routeDuration,
                        chargingStops = emptyList(),
                        totalEnergyRequired = calculateEnergyRequired(
                            routeDistanceKm,
                            request.vehicleInfo
                        ),
                        polyline = primaryRoute.overviewPolyline.points
                    )
                ))
                return@flow
            }
            
            // Need charging - find stations along route
            chargingStationRepository.getStationsAlongRoute(waypoints).collect { result ->
                result.onSuccess { stations ->
                    val filteredStations = filterCompatibleStations(
                        stations,
                        request.vehicleInfo,
                        request.preferFastCharging
                    )
                    
                    if (filteredStations.isEmpty()) {
                        emit(RouteResult.Error(
                            "No compatible charging stations found",
                            ErrorCode.NO_CHARGING_STATIONS
                        ))
                        return@collect
                    }
                    
                    // Plan charging stops
                    val chargingStops = planChargingStops(
                        waypoints = waypoints,
                        stations = filteredStations,
                        vehicleInfo = request.vehicleInfo,
                        routeDistanceKm = routeDistanceKm,
                        minimumBatteryPercent = request.minimumBatteryPercent
                    )
                    
                    emit(RouteResult.Success(
                        Route(
                            waypoints = waypoints,
                            distanceMeters = routeDistance,
                            durationSeconds = routeDuration,
                            chargingStops = chargingStops,
                            totalEnergyRequired = calculateEnergyRequired(
                                routeDistanceKm,
                                request.vehicleInfo
                            ),
                            polyline = primaryRoute.overviewPolyline.points
                        )
                    ))
                }.onFailure { error ->
                    emit(RouteResult.Error(
                        error.message ?: "Unknown error",
                        ErrorCode.NETWORK_ERROR
                    ))
                }
            }
            
        } catch (e: Exception) {
            emit(RouteResult.Error(
                e.message ?: "Failed to calculate route",
                ErrorCode.NETWORK_ERROR
            ))
        }
    }
    
    /**
     * Extract waypoints from directions response
     */
    private fun extractWaypoints(route: com.ev.routeplanner.data.api.DirectionsRoute): List<LatLng> {
        val waypoints = mutableListOf<LatLng>()
        
        route.legs.forEach { leg ->
            waypoints.add(LatLng(leg.startLocation.lat, leg.startLocation.lng))
            leg.steps.forEach { step ->
                waypoints.add(LatLng(step.endLocation.lat, step.endLocation.lng))
            }
        }
        
        return waypoints
    }
    
    /**
     * Filter stations compatible with vehicle
     */
    private fun filterCompatibleStations(
        stations: List<ChargingStation>,
        vehicleInfo: VehicleInfo,
        preferFast: Boolean
    ): List<ChargingStation> {
        return stations.filter { station ->
            // Check connector compatibility
            val hasCompatibleConnector = station.connectorTypes.any { connector ->
                vehicleInfo.supportedConnectors.contains(connector)
            }
            
            // Check availability
            val isAvailable = station.availabilityStatus == AvailabilityStatus.AVAILABLE
            
            // Check if fast charging if preferred
            val meetsPowerRequirement = !preferFast || station.powerKw >= 50.0
            
            hasCompatibleConnector && isAvailable && meetsPowerRequirement
        }.sortedByDescending { it.powerKw }
    }
    
    /**
     * Plan optimal charging stops along the route
     */
    private fun planChargingStops(
        waypoints: List<LatLng>,
        stations: List<ChargingStation>,
        vehicleInfo: VehicleInfo,
        routeDistanceKm: Double,
        minimumBatteryPercent: Double
    ): List<ChargingStop> {
        val stops = mutableListOf<ChargingStop>()
        var currentBattery = vehicleInfo.currentBatteryPercent
        var distanceCovered = 0.0
        val maxRange = vehicleInfo.rangeKm
        val safetyMargin = 0.1 // 10% safety margin
        
        var stopSequence = 1
        
        while (distanceCovered < routeDistanceKm) {
            val remainingDistance = routeDistanceKm - distanceCovered
            val currentRange = maxRange * (currentBattery / 100.0)
            val usableRange = currentRange * (1 - safetyMargin)
            
            if (usableRange >= remainingDistance) {
                // Can reach destination
                break
            }
            
            // Need a charging stop
            val targetStopDistance = distanceCovered + (usableRange * 0.8)
            
            // Find best station near target distance
            val bestStation = findBestStationAtDistance(
                stations,
                waypoints,
                targetStopDistance,
                routeDistanceKm
            ) ?: break
            
            // Calculate battery at arrival
            val distanceToStation = targetStopDistance - distanceCovered
            val batteryUsed = (distanceToStation / maxRange) * 100.0
            val arrivalBattery = currentBattery - batteryUsed
            
            // Charge to 80% for fast charging or 100% if last stop
            val targetCharge = if (targetStopDistance + maxRange * 0.8 < routeDistanceKm) 80.0 else 95.0
            val requiredCharge = targetCharge - arrivalBattery
            val chargingTime = vehicleInfo.estimateChargingTime(targetCharge, bestStation.powerKw)
            
            stops.add(ChargingStop(
                station = bestStation,
                arrivalBatteryPercent = arrivalBattery,
                requiredChargePercent = requiredCharge,
                estimatedChargingTimeMinutes = chargingTime,
                sequenceNumber = stopSequence++
            ))
            
            currentBattery = targetCharge
            distanceCovered = targetStopDistance
        }
        
        return stops
    }
    
    /**
     * Find the best charging station at a target distance
     */
    private fun findBestStationAtDistance(
        stations: List<ChargingStation>,
        waypoints: List<LatLng>,
        targetDistance: Double,
        totalDistance: Double
    ): ChargingStation? {
        // Simplified: return first available high-power station
        // In real implementation, calculate actual distances along route
        return stations.firstOrNull { it.powerKw >= 50.0 }
    }
    
    /**
     * Calculate energy required for the route
     */
    private fun calculateEnergyRequired(distanceKm: Double, vehicleInfo: VehicleInfo): Double {
        return (distanceKm / 100.0) * vehicleInfo.efficiencyKwhPer100Km
    }
}

