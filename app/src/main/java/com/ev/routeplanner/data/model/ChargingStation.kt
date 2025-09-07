package com.ev.routeplanner.data.model

import com.google.android.gms.maps.model.LatLng

/**
 * Data model representing an EV charging station
 */
data class ChargingStation(
    val id: String,
    val name: String,
    val location: LatLng,
    val address: String,
    val availabilityStatus: AvailabilityStatus,
    val connectorTypes: List<ConnectorType>,
    val powerKw: Double,
    val pricePerKwh: Double?,
    val distance: Double? = null,
    val rating: Double? = null,
    val totalChargers: Int,
    val availableChargers: Int,
    val operatorName: String
)

enum class AvailabilityStatus {
    AVAILABLE,
    OCCUPIED,
    UNKNOWN,
    OUT_OF_SERVICE
}

enum class ConnectorType {
    CCS,           // Combined Charging System
    CHAdeMO,       // CHAdeMO fast charging
    TYPE_2,        // Type 2 (Mennekes)
    TESLA,         // Tesla Supercharger
    J1772          // J1772 (Level 2)
}

/**
 * Extension function to determine if it's a fast charger
 */
fun ChargingStation.isFastCharger(): Boolean = powerKw >= 50.0

/**
 * Extension function to get human-readable charging speed
 */
fun ChargingStation.getChargingSpeed(): String {
    return when {
        powerKw >= 150.0 -> "Ultra Fast"
        powerKw >= 50.0 -> "Fast"
        powerKw >= 22.0 -> "Rapid"
        else -> "Standard"
    }
}

