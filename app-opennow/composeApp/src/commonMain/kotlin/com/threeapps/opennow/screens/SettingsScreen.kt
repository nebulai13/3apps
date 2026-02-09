package com.threeapps.opennow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    var notifications by remember { mutableStateOf(true) }
    var useLocation by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Settings") })

        ListItem(
            headlineContent = { Text("Location Services") },
            supportingContent = { Text("Use your location to find nearby places") },
            leadingContent = { Icon(Icons.Default.LocationOn, null) },
            trailingContent = { Switch(checked = useLocation, onCheckedChange = { useLocation = it }) }
        )
        HorizontalDivider()

        ListItem(
            headlineContent = { Text("Notifications") },
            supportingContent = { Text("Get alerts when favorites are open") },
            leadingContent = { Icon(Icons.Default.Notifications, null) },
            trailingContent = { Switch(checked = notifications, onCheckedChange = { notifications = it }) }
        )
        HorizontalDivider()

        ListItem(
            headlineContent = { Text("Search Radius") },
            supportingContent = { Text("5 km") },
            leadingContent = { Icon(Icons.Default.Search, null) }
        )
        HorizontalDivider()

        ListItem(
            headlineContent = { Text("About") },
            supportingContent = { Text("Version 1.0.0") },
            leadingContent = { Icon(Icons.Default.Info, null) }
        )
    }
}
