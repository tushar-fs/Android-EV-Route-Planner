package com.ev.routeplanner.data.model

/**
 * EV vehicle information for route planning
 */
data class VehicleInfo(
    val batteryCapacityKwh: Double,
    val currentBatteryPercent: Double,
    val rangeKm: Double,
    val efficiencyKwhPer100Km: Double,
    val supportedConnectors: List<ConnectorType>,
    val maxChargingPowerKw: Double,
    val make: String,
    val model: String
) {
    /**
     * Calculate current range in kilometers
     */
    fun getCurrentRangeKm(): Double {
        return rangeKm * (currentBatteryPercent / 100.0)
    }

    /**
     * Calculate energy available in kWh
     */
    fun getAvailableEnergyKwh(): Double {
        return batteryCapacityKwh * (currentBatteryPercent / 100.0)
    }

    /**
     * Estimate charging time to reach target percentage
     */
    fun estimateChargingTime(
        targetPercent: Double,
        chargingPowerKw: Double
    ): Int {
        val effectivePower = minOf(chargingPowerKw, maxChargingPowerKw)
        val energyNeeded = batteryCapacityKwh * (targetPercent - currentBatteryPercent) / 100.0
        
        if (energyNeeded <= 0) return 0
        
        // Charging curve approximation (slower as battery fills)
        val chargingCurveMultiplier = if (targetPercent > 80) 1.5 else 1.0
        
        return ((energyNeeded / effectivePower * 60) * chargingCurveMultiplier).toInt()
    }
}

/**
 * Companion object with predefined vehicle profiles
 */
object VehicleProfiles {
    val TESLA_MODEL_3_LR = VehicleInfo(
        batteryCapacityKwh = 82.0,
        currentBatteryPercent = 80.0,
        rangeKm = 580.0,
        efficiencyKwhPer100Km = 14.1,
        supportedConnectors = listOf(ConnectorType.TESLA, ConnectorType.CCS),
        maxChargingPowerKw = 250.0,
        make = "Tesla",
        model = "Model 3 Long Range"
    )

    val NISSAN_LEAF = VehicleInfo(
        batteryCapacityKwh = 62.0,
        currentBatteryPercent = 80.0,
        rangeKm = 385.0,
        efficiencyKwhPer100Km = 16.1,
        supportedConnectors = listOf(ConnectorType.CHAdeMO, ConnectorType.TYPE_2),
        maxChargingPowerKw = 100.0,
        make = "Nissan",
        model = "Leaf e+"
    )

    val CHEVY_BOLT = VehicleInfo(
        batteryCapacityKwh = 66.0,
        currentBatteryPercent = 80.0,
        rangeKm = 417.0,
        efficiencyKwhPer100Km = 15.8,
        supportedConnectors = listOf(ConnectorType.CCS, ConnectorType.J1772),
        maxChargingPowerKw = 55.0,
        make = "Chevrolet",
        model = "Bolt EV"
    )
}

