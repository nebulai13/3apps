package com.threeapps.opennow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class CategoryItem(
    val id: String,
    val name: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersScreen(
    selectedCategories: List<String>,
    onCategoriesChange: (List<String>) -> Unit
) {
    val categories = listOf(
        CategoryItem("grocery", "Supermarkets", Icons.Default.ShoppingCart),
        CategoryItem("hardware", "Hardware Stores", Icons.Default.Build),
        CategoryItem("fastfood", "Fast Food", Icons.Default.Face),
        CategoryItem("tobacco", "Tobacco/Trafik", Icons.Default.Star),
        CategoryItem("pharmacy", "Pharmacies", Icons.Default.Home),
        CategoryItem("gas_station", "Gas Stations", Icons.Default.LocationOn),
        CategoryItem("restaurant", "Restaurants", Icons.Default.DateRange),
        CategoryItem("cafe", "Cafes", Icons.Default.Face),
        CategoryItem("bakery", "Bakeries", Icons.Default.ShoppingCart)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Filter Categories") },
            actions = {
                TextButton(onClick = { onCategoriesChange(emptyList()) }) {
                    Text("Clear All")
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = category.id in selectedCategories

                Card(
                    onClick = {
                        onCategoriesChange(
                            if (isSelected) selectedCategories - category.id
                            else selectedCategories + category.id
                        )
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row {
                            Icon(category.icon, null)
                            Spacer(Modifier.width(16.dp))
                            Text(category.name, style = MaterialTheme.typography.bodyLarge)
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
