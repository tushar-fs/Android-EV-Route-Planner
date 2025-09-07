package com.ev.routeplanner.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng

/**
 * Dialog for route planning input
 */
@Composable
fun RoutePlannerDialog(
    currentLocation: LatLng,
    onDismiss: () -> Unit,
    onPlanRoute: (origin: LatLng, destination: LatLng) -> Unit,
    modifier: Modifier = Modifier
) {
    var originLat by remember { mutableStateOf(currentLocation.latitude.toString()) }
    var originLng by remember { mutableStateOf(currentLocation.longitude.toString()) }
    var destLat by remember { mutableStateOf("") }
    var destLng by remember { mutableStateOf("") }
    var useCurrentLocation by remember { mutableStateOf(true) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan EV Route") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Origin section
                Text(
                    "Origin",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = originLat,
                        onValueChange = { originLat = it },
                        label = { Text("Latitude") },
                        enabled = !useCurrentLocation,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = originLng,
                        onValueChange = { originLng = it },
                        label = { Text("Longitude") },
                        enabled = !useCurrentLocation,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = useCurrentLocation,
                        onCheckedChange = { 
                            useCurrentLocation = it
                            if (it) {
                                originLat = currentLocation.latitude.toString()
                                originLng = currentLocation.longitude.toString()
                            }
                        }
                    )
                    Text("Use current location")
                }
                
                Divider()
                
                // Destination section
                Text(
                    "Destination",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = destLat,
                        onValueChange = { destLat = it },
                        label = { Text("Latitude") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = destLng,
                        onValueChange = { destLng = it },
                        label = { Text("Longitude") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                // Quick destination buttons
                Text(
                    "Quick Destinations",
                    style = MaterialTheme.typography.labelMedium
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            // LA
                            destLat = "34.0522"
                            destLng = "-118.2437"
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("LA", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            // San Diego
                            destLat = "32.7157"
                            destLng = "-117.1611"
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SD", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            // SF
                            destLat = "37.7749"
                            destLng = "-122.4194"
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SF", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val origin = LatLng(
                        originLat.toDoubleOrNull() ?: currentLocation.latitude,
                        originLng.toDoubleOrNull() ?: currentLocation.longitude
                    )
                    val destination = LatLng(
                        destLat.toDoubleOrNull() ?: return@Button,
                        destLng.toDoubleOrNull() ?: return@Button
                    )
                    onPlanRoute(origin, destination)
                },
                enabled = destLat.isNotBlank() && destLng.isNotBlank()
            ) {
                Text("Plan Route")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

