package com.threeapps.opennow.navigation

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import com.threeapps.opennow.screens.*

sealed class Screen(val route: String, val title: String) {
    object Map : Screen("map", "Map")
    object List : Screen("list", "List")
    object Filters : Screen("filters", "Filters")
    object Favorites : Screen("favorites", "Favorites")
    object Settings : Screen("settings", "Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.List) }
    var selectedCategories by remember { mutableStateOf<List<String>>(emptyList()) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "List") },
                    label = { Text("List") },
                    selected = currentScreen == Screen.List,
                    onClick = { currentScreen = Screen.List }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "Map") },
                    label = { Text("Map") },
                    selected = currentScreen == Screen.Map,
                    onClick = { currentScreen = Screen.Map }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Menu, contentDescription = "Filters") },
                    label = { Text("Filters") },
                    selected = currentScreen == Screen.Filters,
                    onClick = { currentScreen = Screen.Filters }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Star, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    selected = currentScreen == Screen.Favorites,
                    onClick = { currentScreen = Screen.Favorites }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentScreen == Screen.Settings,
                    onClick = { currentScreen = Screen.Settings }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (currentScreen) {
                Screen.List -> ListScreen(selectedCategories)
                Screen.Map -> MapScreen(selectedCategories)
                Screen.Filters -> FiltersScreen(
                    selectedCategories = selectedCategories,
                    onCategoriesChange = { selectedCategories = it }
                )
                Screen.Favorites -> FavoritesScreen()
                Screen.Settings -> SettingsScreen()
            }
        }
    }
}
