package com.ev.routeplanner.data.api

import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Mock implementation of ChargingStationApi for development and testing
 * In production, replace with actual API implementation using Retrofit
 */
class MockChargingStationApi : ChargingStationApi {
    
    private val mockStations = generateMockStations()
    
    override suspend fun searchNearby(
        location: LatLng,
        radiusKm: Double,
        minPowerKw: Double?,
        connectorTypes: List<String>?
    ): List<ChargingStationDto> {
        delay(300) // Simulate network delay
        
        return mockStations.filter { station ->
            val distance = calculateDistance(
                location.latitude, location.longitude,
                station.latitude, station.longitude
            )
            
            val withinRadius = distance <= radiusKm
            val meetsPowerRequirement = minPowerKw == null || station.powerKw >= minPowerKw
            val hasConnector = connectorTypes == null || 
                station.connectorTypes.any { it in connectorTypes }
            
            withinRadius && meetsPowerRequirement && hasConnector
        }
    }
    
    override suspend fun getStationsAlongRoute(
        waypoints: List<LatLng>,
        corridorWidthKm: Double
    ): List<ChargingStationDto> {
        delay(300) // Simulate network delay
        
        // Return stations near any waypoint
        return mockStations.filter { station ->
            waypoints.any { waypoint ->
                val distance = calculateDistance(
                    waypoint.latitude, waypoint.longitude,
                    station.latitude, station.longitude
                )
                distance <= corridorWidthKm
            }
        }
    }
    
    override suspend fun getStationAvailability(stationId: String): StationAvailabilityDto {
        delay(200) // Simulate network delay
        
        val station = mockStations.find { it.id == stationId }
            ?: throw IllegalArgumentException("Station not found")
        
        return StationAvailabilityDto(
            stationId = stationId,
            availableChargers = station.availableChargers,
            totalChargers = station.totalChargers,
            lastUpdated = System.currentTimeMillis(),
            estimatedWaitMinutes = if (station.availableChargers == 0) 15 else null
        )
    }
    
    /**
     * Calculate distance between two coordinates in kilometers
     */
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
    
    /**
     * Generate mock charging stations for testing
     */
    private fun generateMockStations(): List<ChargingStationDto> {
        // Sample locations across California (SF Bay Area to LA area)
        val locations = listOf(
            Pair(37.7749, -122.4194) to "San Francisco",
            Pair(37.3861, -122.0839) to "Mountain View",
            Pair(37.3382, -121.8863) to "San Jose",
            Pair(36.7783, -119.4179) to "Fresno",
            Pair(35.3733, -119.0187) to "Bakersfield",
            Pair(34.0522, -118.2437) to "Los Angeles",
            Pair(33.7701, -118.1937) to "Long Beach",
            Pair(32.7157, -117.1611) to "San Diego"
        )
        
        val operators = listOf("Tesla Supercharger", "EVgo", "ChargePoint", "Electrify America")
        val connectorOptions = listOf(
            listOf("CCS", "TYPE_2"),
            listOf("CHADEMO", "TYPE_2"),
            listOf("TESLA"),
            listOf("CCS", "CHADEMO")
        )
        
        return locations.flatMapIndexed { index, (coords, city) ->
            // Create 2-3 stations per location
            (1..Random.nextInt(2, 4)).map { stationNum ->
                val (lat, lon) = coords
                // Add slight variation to coordinates
                val latOffset = Random.nextDouble(-0.02, 0.02)
                val lonOffset = Random.nextDouble(-0.02, 0.02)
                
                val totalChargers = Random.nextInt(4, 12)
                val availableChargers = Random.nextInt(0, totalChargers + 1)
                val powerKw = listOf(50.0, 150.0, 250.0, 350.0).random()
                
                ChargingStationDto(
                    id = "station_${index}_$stationNum",
                    name = "${operators.random()} - $city #$stationNum",
                    latitude = lat + latOffset,
                    longitude = lon + lonOffset,
                    address = "$stationNum Main St, $city, CA",
                    availabilityStatus = if (availableChargers > 0) "AVAILABLE" else "OCCUPIED",
                    connectorTypes = connectorOptions.random(),
                    powerKw = powerKw,
                    pricePerKwh = Random.nextDouble(0.25, 0.55),
                    rating = Random.nextDouble(3.5, 5.0),
                    totalChargers = totalChargers,
                    availableChargers = availableChargers,
                    operatorName = operators.random()
                )
            }
        }
    }
}

