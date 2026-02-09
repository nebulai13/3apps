package com.threeapps.groceries.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.threeapps.groceries.components.SearchBar
import com.threeapps.shared.models.GroceryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductComparisonScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var comparisonProduct by remember { mutableStateOf<String?>(null) }

    val comparisonData = remember(comparisonProduct) {
        if (comparisonProduct == null) emptyMap()
        else mapOf(
            "billa" to listOf(
                GroceryItem("1", "$comparisonProduct 1kg", "Eigenmarke", 1.99, 1.99, "kg", 1.0, null, "", "billa"),
                GroceryItem("2", "$comparisonProduct Premium 500g", "Premium", 2.49, 4.98, "kg", 0.5, null, "", "billa")
            ),
            "spar" to listOf(
                GroceryItem("3", "$comparisonProduct 1kg", "S-Budget", 1.79, 1.79, "kg", 1.0, null, "", "spar"),
                GroceryItem("4", "$comparisonProduct Bio 750g", "Spar Natur", 3.29, 4.39, "kg", 0.75, null, "", "spar")
            ),
            "hofer" to listOf(
                GroceryItem("5", "$comparisonProduct 1.5kg", "Eigenmarke", 2.29, 1.53, "kg", 1.5, null, "", "hofer")
            ),
            "lidl" to listOf(
                GroceryItem("6", "$comparisonProduct 1kg", "Milbona", 1.89, 1.89, "kg", 1.0, null, "", "lidl")
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Price Comparison") })

        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = { comparisonProduct = searchQuery },
            placeholder = "Enter product to compare...",
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )

        if (comparisonData.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Search for a product to compare prices across stores")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                comparisonData.forEach { (store, items) ->
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = store.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                items.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.bodyMedium)
                                            item.brand?.let {
                                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("€${"%.2f".format(item.price)}", style = MaterialTheme.typography.titleSmall)
                                            Text("€${"%.2f".format(item.pricePerUnit)}/kg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
