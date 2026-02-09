package com.threeapps.groceries.navigation

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import com.threeapps.groceries.screens.*

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Home")
    object Search : Screen("search", "Search")
    object Compare : Screen("compare", "Compare")
    object ShoppingList : Screen("shopping_list", "Shopping List")
    object Settings : Screen("settings", "Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = currentScreen == Screen.Home,
                    onClick = { currentScreen = Screen.Home }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") },
                    selected = currentScreen == Screen.Search,
                    onClick = { currentScreen = Screen.Search }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Refresh, contentDescription = "Compare") },
                    label = { Text("Compare") },
                    selected = currentScreen == Screen.Compare,
                    onClick = { currentScreen = Screen.Compare }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "List") },
                    label = { Text("List") },
                    selected = currentScreen == Screen.ShoppingList,
                    onClick = { currentScreen = Screen.ShoppingList }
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
                Screen.Home -> HomeScreen(
                    onSearch = { query ->
                        searchQuery = query
                        currentScreen = Screen.Search
                    }
                )
                Screen.Search -> SearchResultsScreen(initialQuery = searchQuery)
                Screen.Compare -> ProductComparisonScreen()
                Screen.ShoppingList -> ShoppingListScreen()
                Screen.Settings -> SettingsScreen()
            }
        }
    }
}
