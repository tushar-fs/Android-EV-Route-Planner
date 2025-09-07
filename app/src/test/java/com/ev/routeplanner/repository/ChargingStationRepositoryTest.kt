package com.ev.routeplanner.repository

import com.ev.routeplanner.data.api.ChargingStationApi
import com.ev.routeplanner.data.api.ChargingStationDto
import com.ev.routeplanner.data.api.StationAvailabilityDto
import com.ev.routeplanner.data.model.ConnectorType
import com.ev.routeplanner.data.repository.ChargingStationRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Unit tests for ChargingStationRepository
 */
class ChargingStationRepositoryTest {
    
    @Mock
    private lateinit var api: ChargingStationApi
    
    private lateinit var repository: ChargingStationRepository
    
    private val testLocation = LatLng(37.7749, -122.4194)
    private val testStationDto = ChargingStationDto(
        id = "test_1",
        name = "Test Station",
        latitude = 37.7749,
        longitude = -122.4194,
        address = "123 Test St",
        availabilityStatus = "AVAILABLE",
        connectorTypes = listOf("CCS", "TYPE_2"),
        powerKw = 150.0,
        pricePerKwh = 0.40,
        rating = 4.5,
        totalChargers = 8,
        availableChargers = 3,
        operatorName = "TestCo"
    )
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = ChargingStationRepository(api)
    }
    
    @Test
    fun `searchNearby should return mapped charging stations on success`() = runTest {
        // Given
        val stations = listOf(testStationDto)
        whenever(api.searchNearby(any(), any(), any(), any())).thenReturn(stations)
        
        // When
        val result = repository.searchNearby(testLocation, 50.0).first()
        
        // Then
        assertTrue(result.isSuccess)
        val mappedStations = result.getOrNull()
        assertEquals(1, mappedStations?.size)
        assertEquals("test_1", mappedStations?.first()?.id)
        assertEquals("Test Station", mappedStations?.first()?.name)
    }
    
    @Test
    fun `searchNearby should return failure on exception`() = runTest {
        // Given
        val exception = RuntimeException("Network error")
        whenever(api.searchNearby(any(), any(), any(), any())).thenThrow(exception)
        
        // When
        val result = repository.searchNearby(testLocation, 50.0).first()
        
        // Then
        assertTrue(result.isFailure)
    }
    
    @Test
    fun `searchNearby should pass connector types correctly`() = runTest {
        // Given
        val connectorTypes = listOf(ConnectorType.CCS, ConnectorType.TYPE_2)
        whenever(api.searchNearby(any(), any(), any(), any())).thenReturn(listOf(testStationDto))
        
        // When
        repository.searchNearby(testLocation, 50.0, connectorTypes = connectorTypes).first()
        
        // Then
        verify(api).searchNearby(
            location = testLocation,
            radiusKm = 50.0,
            minPowerKw = null,
            connectorTypes = listOf("CCS", "TYPE_2")
        )
    }
    
    @Test
    fun `getStationsAlongRoute should return stations along route`() = runTest {
        // Given
        val waypoints = listOf(
            LatLng(37.7749, -122.4194),
            LatLng(37.5, -122.0),
            LatLng(37.3, -121.9)
        )
        whenever(api.getStationsAlongRoute(any(), any())).thenReturn(listOf(testStationDto))
        
        // When
        val result = repository.getStationsAlongRoute(waypoints).first()
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
    }
    
    @Test
    fun `refreshStationAvailability should return available chargers count`() = runTest {
        // Given
        val stationId = "test_1"
        val availabilityDto = StationAvailabilityDto(
            stationId = stationId,
            availableChargers = 5,
            totalChargers = 8,
            lastUpdated = System.currentTimeMillis(),
            estimatedWaitMinutes = null
        )
        whenever(api.getStationAvailability(stationId)).thenReturn(availabilityDto)
        
        // When
        val result = repository.refreshStationAvailability(stationId)
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(5, result.getOrNull())
    }
    
    @Test
    fun `refreshStationAvailability should return failure on exception`() = runTest {
        // Given
        val stationId = "test_1"
        val exception = RuntimeException("API error")
        whenever(api.getStationAvailability(stationId)).thenThrow(exception)
        
        // When
        val result = repository.refreshStationAvailability(stationId)
        
        // Then
        assertTrue(result.isFailure)
    }
}

