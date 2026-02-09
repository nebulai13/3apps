package com.threeapps.groceries.screens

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

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Settings") })

        ListItem(
            headlineContent = { Text("Price Alert Notifications") },
            supportingContent = { Text("Get notified when prices drop") },
            leadingContent = { Icon(Icons.Default.Notifications, null) },
            trailingContent = { Switch(checked = notifications, onCheckedChange = { notifications = it }) }
        )
        HorizontalDivider()

        ListItem(
            headlineContent = { Text("Preferred Stores") },
            supportingContent = { Text("Billa, Spar, Hofer, Lidl") },
            leadingContent = { Icon(Icons.Default.Star, null) }
        )
        HorizontalDivider()

        ListItem(
            headlineContent = { Text("About") },
            supportingContent = { Text("Version 1.0.0") },
            leadingContent = { Icon(Icons.Default.Info, null) }
        )
    }
}
