package com.ev.routeplanner.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ev.routeplanner.data.model.VehicleInfo

/**
 * Bottom bar showing vehicle information and battery status
 */
@Composable
fun VehicleInfoBar(
    vehicleInfo: VehicleInfo,
    onBatteryChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var showBatteryDialog by remember { mutableStateOf(false) }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vehicle info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ElectricCar,
                    contentDescription = "Vehicle",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "${vehicleInfo.make} ${vehicleInfo.model}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${vehicleInfo.getCurrentRangeKm().toInt()} km range",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Battery status
            FilledTonalButton(
                onClick = { showBatteryDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = "Battery",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("${vehicleInfo.currentBatteryPercent.toInt()}%")
            }
        }
    }
    
    // Battery level dialog
    if (showBatteryDialog) {
        BatteryLevelDialog(
            currentLevel = vehicleInfo.currentBatteryPercent,
            onDismiss = { showBatteryDialog = false },
            onConfirm = { level ->
                onBatteryChange(level)
                showBatteryDialog = false
            }
        )
    }
}

/**
 * Dialog to adjust battery level
 */
@Composable
fun BatteryLevelDialog(
    currentLevel: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var sliderValue by remember { mutableFloatStateOf(currentLevel.toFloat()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Battery Level") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${sliderValue.toInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 0f..100f,
                    steps = 19 // 5% increments
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(sliderValue.toDouble()) }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

