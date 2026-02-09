package com.threeapps.opennow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.threeapps.opennow.components.StoreCard
import com.threeapps.shared.models.Location

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(selectedCategories: List<String>) {
    var openNowOnly by remember { mutableStateOf(true) }

    val mockLocations = remember {
        listOf(
            Location("1", "Billa Hauptstraße", "Hauptstraße 1, 1010 Wien", 48.2082, 16.3738, "grocery", 250, true, "07:00", "20:00"),
            Location("2", "Spar Mariahilfer", "Mariahilfer Str. 50, 1060 Wien", 48.1983, 16.3519, "grocery", 450, true, "07:30", "19:30"),
            Location("3", "OBI Baumarkt", "Industriestr. 10, 1100 Wien", 48.1803, 16.3789, "hardware", 1200, true, "08:00", "19:00"),
            Location("4", "McDonald's", "Kärntner Str. 25, 1010 Wien", 48.2066, 16.3711, "fastfood", 350, true, "06:00", "00:00"),
            Location("5", "Trafik Central", "Stephansplatz 1, 1010 Wien", 48.2089, 16.3728, "tobacco", 150, false, "08:00", "18:00"),
            Location("6", "Apotheke Zur Mariahilf", "Mariahilfer Str. 100, 1070 Wien", 48.1961, 16.3481, "pharmacy", 800, true, "08:00", "18:30")
        )
    }

    val filteredLocations = mockLocations.filter { loc ->
        (!openNowOnly || loc.isOpen) &&
        (selectedCategories.isEmpty() || loc.category in selectedCategories)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Open Now") },
            actions = {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                    Text("Open now", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = openNowOnly, onCheckedChange = { openNowOnly = it })
                }
            }
        )

        if (filteredLocations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.LocationOn, null, Modifier.size(64.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Text("No locations found")
                    Text("Try adjusting your filters", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredLocations) { location ->
                    StoreCard(location = location, onClick = { })
                }
            }
        }
    }
}
