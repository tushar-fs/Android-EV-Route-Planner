package com.ev.routeplanner.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ev.routeplanner.data.model.*
import com.ev.routeplanner.data.repository.ChargingStationRepository
import com.ev.routeplanner.data.repository.RouteRepository
import com.ev.routeplanner.ui.viewmodel.MapUiState
import com.ev.routeplanner.ui.viewmodel.MapViewModel
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Unit tests for MapViewModel
 * Demonstrates testing of ViewModel with Flow and StateFlow
 */
@ExperimentalCoroutinesApi
class MapViewModelTest {
    
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private val testDispatcher = StandardTestDispatcher()
    
    @Mock
    private lateinit var routeRepository: RouteRepository
    
    @Mock
    private lateinit var chargingStationRepository: ChargingStationRepository
    
    private lateinit var viewModel: MapViewModel
    
    // Test data
    private val testOrigin = LatLng(37.7749, -122.4194)
    private val testDestination = LatLng(34.0522, -118.2437)
    private val testStation = ChargingStation(
        id = "test_station_1",
        name = "Test Supercharger",
        location = LatLng(37.5, -122.0),
        address = "123 Test St",
        availabilityStatus = AvailabilityStatus.AVAILABLE,
        connectorTypes = listOf(ConnectorType.CCS),
        powerKw = 150.0,
        pricePerKwh = 0.40,
        totalChargers = 8,
        availableChargers = 3,
        operatorName = "TestCo",
        rating = 4.5
    )
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        viewModel = MapViewModel(routeRepository, chargingStationRepository)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state should be Initial`() {
        // Given
        val initialState = viewModel.uiState.value
        
        // Then
        assertIs<MapUiState.Initial>(initialState)
    }
    
    @Test
    fun `planRoute should emit Loading then RouteCalculated on success`() = runTest {
        // Given
        val testRoute = Route(
            waypoints = listOf(testOrigin, testDestination),
            distanceMeters = 615000.0,
            durationSeconds = 22140,
            chargingStops = emptyList(),
            totalEnergyRequired = 86.7
        )
        
        whenever(routeRepository.calculateRoute(any())).thenReturn(
            flow { emit(RouteResult.Success(testRoute)) }
        )
        
        // When
        viewModel.planRoute(testOrigin, testDestination)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val finalState = viewModel.uiState.value
        assertIs<MapUiState.RouteCalculated>(finalState)
        assertEquals(testRoute, finalState.route)
        assertEquals(testRoute, viewModel.currentRoute.value)
    }
    
    @Test
    fun `planRoute should emit Error on failure`() = runTest {
        // Given
        val errorMessage = "No route found"
        whenever(routeRepository.calculateRoute(any())).thenReturn(
            flow { emit(RouteResult.Error(errorMessage, ErrorCode.NO_ROUTE_FOUND)) }
        )
        
        // When
        viewModel.planRoute(testOrigin, testDestination)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val finalState = viewModel.uiState.value
        assertIs<MapUiState.Error>(finalState)
        assertEquals(errorMessage, finalState.message)
    }
    
    @Test
    fun `searchNearbyStations should update nearbyStations on success`() = runTest {
        // Given
        val stations = listOf(testStation)
        whenever(chargingStationRepository.searchNearby(any(), any(), any(), any())).thenReturn(
            flow { emit(Result.success(stations)) }
        )
        
        // When
        viewModel.searchNearbyStations(testOrigin)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals(stations, viewModel.nearbyStations.value)
    }
    
    @Test
    fun `searchNearbyStations should emit Error on failure`() = runTest {
        // Given
        val exception = RuntimeException("Network error")
        whenever(chargingStationRepository.searchNearby(any(), any(), any(), any())).thenReturn(
            flow { emit(Result.failure(exception)) }
        )
        
        // When
        viewModel.searchNearbyStations(testOrigin)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val finalState = viewModel.uiState.value
        assertIs<MapUiState.Error>(finalState)
    }
    
    @Test
    fun `selectStation should update selectedStation`() {
        // When
        viewModel.selectStation(testStation)
        
        // Then
        assertEquals(testStation, viewModel.selectedStation.value)
    }
    
    @Test
    fun `selectStation with null should clear selectedStation`() {
        // Given
        viewModel.selectStation(testStation)
        
        // When
        viewModel.selectStation(null)
        
        // Then
        assertNull(viewModel.selectedStation.value)
    }
    
    @Test
    fun `updateVehicleInfo should update vehicleInfo state`() {
        // Given
        val newVehicleInfo = VehicleProfiles.NISSAN_LEAF
        
        // When
        viewModel.updateVehicleInfo(newVehicleInfo)
        
        // Then
        assertEquals(newVehicleInfo, viewModel.vehicleInfo.value)
    }
    
    @Test
    fun `updateBatteryLevel should update vehicle battery percentage`() {
        // Given
        val newBatteryLevel = 65.0
        
        // When
        viewModel.updateBatteryLevel(newBatteryLevel)
        
        // Then
        assertEquals(newBatteryLevel, viewModel.vehicleInfo.value.currentBatteryPercent)
    }
    
    @Test
    fun `updateBatteryLevel should clamp value between 0 and 100`() {
        // When - Test upper bound
        viewModel.updateBatteryLevel(150.0)
        
        // Then
        assertEquals(100.0, viewModel.vehicleInfo.value.currentBatteryPercent)
        
        // When - Test lower bound
        viewModel.updateBatteryLevel(-10.0)
        
        // Then
        assertEquals(0.0, viewModel.vehicleInfo.value.currentBatteryPercent)
    }
    
    @Test
    fun `clearRoute should reset route and state`() = runTest {
        // Given - Setup a route first
        val testRoute = Route(
            waypoints = listOf(testOrigin, testDestination),
            distanceMeters = 615000.0,
            durationSeconds = 22140,
            chargingStops = emptyList(),
            totalEnergyRequired = 86.7
        )
        
        whenever(routeRepository.calculateRoute(any())).thenReturn(
            flow { emit(RouteResult.Success(testRoute)) }
        )
        
        viewModel.planRoute(testOrigin, testDestination)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.clearRoute()
        
        // Then
        assertNull(viewModel.currentRoute.value)
        assertIs<MapUiState.Initial>(viewModel.uiState.value)
    }
    
    @Test
    fun `refreshStationAvailability should update station in list`() = runTest {
        // Given
        val stationId = testStation.id
        val newAvailableChargers = 5
        
        whenever(chargingStationRepository.searchNearby(any(), any(), any(), any())).thenReturn(
            flow { emit(Result.success(listOf(testStation))) }
        )
        
        whenever(chargingStationRepository.refreshStationAvailability(stationId)).thenReturn(
            Result.success(newAvailableChargers)
        )
        
        viewModel.searchNearbyStations(testOrigin)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.refreshStationAvailability(stationId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val updatedStation = viewModel.nearbyStations.value.find { it.id == stationId }
        assertNotNull(updatedStation)
        assertEquals(newAvailableChargers, updatedStation.availableChargers)
    }
}

