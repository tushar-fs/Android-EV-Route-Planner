package com.ev.routeplanner.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ev.routeplanner.data.model.AvailabilityStatus
import com.ev.routeplanner.data.model.ChargingStation
import com.ev.routeplanner.data.model.getChargingSpeed

/**
 * Bottom sheet showing charging station details
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailsSheet(
    station: ChargingStation,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = station.operatorName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, "Refresh")
                }
            }
            
            Divider()
            
            // Availability
            AvailabilityCard(station)
            
            // Location
            LocationCard(station)
            
            // Charging info
            ChargingInfoCard(station)
            
            // Pricing
            station.pricePerKwh?.let { price ->
                PricingCard(price)
            }
            
            // Rating
            station.rating?.let { rating ->
                RatingCard(rating)
            }
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { /* Navigate to station */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Directions, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Navigate")
                }
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Close")
                }
            }
            
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AvailabilityCard(station: ChargingStation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (station.availabilityStatus) {
                AvailabilityStatus.AVAILABLE -> MaterialTheme.colorScheme.primaryContainer
                AvailabilityStatus.OCCUPIED -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Availability",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = station.availabilityStatus.name.replace("_", " "),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${station.availableChargers}/${station.totalChargers}",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Available",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun LocationCard(station: ChargingStation) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column {
                Text(
                    text = "Address",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = station.address,
                    style = MaterialTheme.typography.bodyMedium
                )
                station.distance?.let { distance ->
                    Text(
                        text = "${String.format("%.1f", distance)} km away",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ChargingInfoCard(station: ChargingStation) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Charging Speed",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = station.getChargingSpeed(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Power Output",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "${station.powerKw} kW",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Divider()
            
            Text(
                text = "Connector Types",
                style = MaterialTheme.typography.labelMedium
            )
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                station.connectorTypes.forEach { connector ->
                    AssistChip(
                        onClick = { },
                        label = { Text(connector.name) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.EvStation,
                                null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PricingCard(pricePerKwh: Double) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 16.dp)
                )
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                text = "$${String.format("%.2f", pricePerKwh)}/kWh",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun RatingCard(rating: Double) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 16.dp)
                )
                Text(
                    text = "Rating",
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable () -> Unit
) {
    // Simple implementation - in production use androidx.compose.foundation.layout.FlowRow
    Row(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement
    ) {
        content()
    }
}

