package com.threeapps.opennow.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.threeapps.shared.models.Location
import com.threeapps.opennow.theme.StatusColors

@Composable
fun StoreCard(
    location: Location,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category icon
            val (icon, categoryLabel) = getCategoryInfo(location.category)
            
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(location.name, style = MaterialTheme.typography.titleMedium)
                Text(location.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                Spacer(Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Open status
                    val statusColor = if (location.isOpen) StatusColors.Open else StatusColors.Closed
                    Text(
                        if (location.isOpen) "Open" else "Closed",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier
                            .background(statusColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    
                    Spacer(Modifier.width(8.dp))
                    
                    // Hours
                    location.opensAt?.let { open ->
                        location.closesAt?.let { close ->
                            Text("$open - $close", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Distance
            location.distanceMeters?.let { distance ->
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        if (distance < 1000) "${distance}m" else "${"%.1f".format(distance / 1000.0)}km",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Icon(Icons.Default.LocationOn, null, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun getCategoryInfo(category: String): Pair<ImageVector, String> {
    return when (category) {
        "grocery" -> Icons.Default.ShoppingCart to "Supermarket"
        "hardware" -> Icons.Default.Build to "Hardware"
        "fastfood" -> Icons.Default.Star to "Fast Food"
        "tobacco" -> Icons.Default.Star to "Trafik"
        "pharmacy" -> Icons.Default.Home to "Pharmacy"
        "gas_station" -> Icons.Default.LocationOn to "Gas Station"
        "restaurant" -> Icons.Default.Star to "Restaurant"
        "cafe" -> Icons.Default.Star to "Cafe"
        "bakery" -> Icons.Default.ShoppingCart to "Bakery"
        else -> Icons.Default.LocationOn to "Other"
    }
}
