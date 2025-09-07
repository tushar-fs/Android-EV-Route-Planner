package com.ev.routeplanner.model

import com.ev.routeplanner.data.model.VehicleInfo
import com.ev.routeplanner.data.model.ConnectorType
import org.junit.Test
import kotlin.test.assertEquals

/**
 * Unit tests for VehicleInfo model and calculations
 */
class VehicleInfoTest {
    
    private val testVehicle = VehicleInfo(
        batteryCapacityKwh = 80.0,
        currentBatteryPercent = 80.0,
        rangeKm = 500.0,
        efficiencyKwhPer100Km = 16.0,
        supportedConnectors = listOf(ConnectorType.CCS),
        maxChargingPowerKw = 150.0,
        make = "Test",
        model = "EV"
    )
    
    @Test
    fun `getCurrentRangeKm should calculate correctly`() {
        // When
        val currentRange = testVehicle.getCurrentRangeKm()
        
        // Then
        assertEquals(400.0, currentRange, 0.01) // 500 km * 0.8
    }
    
    @Test
    fun `getAvailableEnergyKwh should calculate correctly`() {
        // When
        val availableEnergy = testVehicle.getAvailableEnergyKwh()
        
        // Then
        assertEquals(64.0, availableEnergy, 0.01) // 80 kWh * 0.8
    }
    
    @Test
    fun `estimateChargingTime should return 0 for negative energy needed`() {
        // Given - vehicle at 80%, trying to charge to 70%
        val targetPercent = 70.0
        
        // When
        val time = testVehicle.estimateChargingTime(targetPercent, 150.0)
        
        // Then
        assertEquals(0, time)
    }
    
    @Test
    fun `estimateChargingTime should calculate time correctly for normal charging`() {
        // Given - charge from 20% to 80% at 100 kW
        val vehicle = testVehicle.copy(currentBatteryPercent = 20.0)
        
        // When
        val time = vehicle.estimateChargingTime(80.0, 100.0)
        
        // Then
        // Energy needed: 80 kWh * (80-20)/100 = 48 kWh
        // Time: 48 / 100 * 60 = 28.8 minutes
        assertEquals(28, time, 5) // Allow 5 min tolerance for rounding
    }
    
    @Test
    fun `estimateChargingTime should apply charging curve for high SOC`() {
        // Given - charge from 70% to 90% (slower charging near full)
        val vehicle = testVehicle.copy(currentBatteryPercent = 70.0)
        
        // When
        val time = vehicle.estimateChargingTime(90.0, 100.0)
        
        // Then
        // Should take longer due to 1.5x multiplier for >80%
        // Energy: 80 * 0.2 = 16 kWh
        // Base time: 16/100 * 60 = 9.6 min
        // With curve: 9.6 * 1.5 = 14.4 min
        assertEquals(14, time, 3)
    }
    
    @Test
    fun `estimateChargingTime should respect max charging power`() {
        // Given - charging power exceeds vehicle max
        val vehicle = testVehicle.copy(
            currentBatteryPercent = 20.0,
            maxChargingPowerKw = 50.0
        )
        
        // When - try to charge at 150 kW (will be limited to 50 kW)
        val time = vehicle.estimateChargingTime(80.0, 150.0)
        
        // Then
        // Energy: 80 * 0.6 = 48 kWh
        // Time at 50 kW: 48/50 * 60 = 57.6 min
        assertEquals(57, time, 5)
    }
}

