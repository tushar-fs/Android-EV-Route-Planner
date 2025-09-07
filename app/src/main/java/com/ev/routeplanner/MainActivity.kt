package com.ev.routeplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ev.routeplanner.ui.components.MapScreen
import com.ev.routeplanner.ui.theme.EVRoutePlannerTheme
import com.ev.routeplanner.ui.viewmodel.MapViewModel
import com.ev.routeplanner.ui.viewmodel.MapViewModelFactory

/**
 * Main Activity - Entry point for the EV Route Planner application
 * Demonstrates MVVM architecture with Jetpack Compose
 */
class MainActivity : ComponentActivity() {
    
    // ViewModel instance using factory
    private val viewModel: MapViewModel by viewModels { MapViewModelFactory() }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            EVRoutePlannerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MapScreen(viewModel = viewModel)
                }
            }
        }
    }
}

