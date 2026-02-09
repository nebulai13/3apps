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
import com.threeapps.groceries.components.GroceryCard
import com.threeapps.shared.models.GroceryItem

@Composable
fun SearchResultsScreen(initialQuery: String) {
    var query by remember { mutableStateOf(initialQuery) }
    var sortBy by remember { mutableStateOf("price_per_unit") }
    var selectedStores by remember { mutableStateOf<List<String>>(emptyList()) }
    var onSaleOnly by remember { mutableStateOf(false) }

    val mockResults = remember(query) {
        if (query.isBlank()) emptyList()
        else listOf(
            GroceryItem("1", "Kartoffeln festkochend 2.5kg", "Eigenmarke", 2.99, 1.20, "kg", 2.5, null, "https://billa.at/1", "billa", isOnSale = true, originalPrice = 3.49),
            GroceryItem("2", "Kartoffeln mehlig 2kg", "Eigenmarke", 2.49, 1.25, "kg", 2.0, null, "https://spar.at/2", "spar"),
            GroceryItem("3", "Bio-Kartoffeln 1.5kg", "Bio", 3.99, 2.66, "kg", 1.5, null, "https://hofer.at/3", "hofer"),
            GroceryItem("4", "Kartoffeln vorwiegend festkochend 2kg", null, 1.99, 1.00, "kg", 2.0, null, "https://lidl.at/4", "lidl", isOnSale = true, originalPrice = 2.29)
        )
    }

    val sortedResults = when (sortBy) {
        "price" -> mockResults.sortedBy { it.price }
        "price_per_unit" -> mockResults.sortedBy { it.pricePerUnit ?: Double.MAX_VALUE }
        else -> mockResults
    }.filter { item ->
        (selectedStores.isEmpty() || item.store in selectedStores) &&
        (!onSaleOnly || item.isOnSale)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchBar(
                query = query,
                onQueryChange = { query = it },
                onSearch = { },
                placeholder = "Search groceries...",
                modifier = Modifier.weight(1f)
            )
        }

        // Filters
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = sortBy == "price_per_unit",
                onClick = { sortBy = "price_per_unit" },
                label = { Text("Best €/kg") }
            )
            FilterChip(
                selected = sortBy == "price",
                onClick = { sortBy = "price" },
                label = { Text("Cheapest") }
            )
            FilterChip(
                selected = onSaleOnly,
                onClick = { onSaleOnly = !onSaleOnly },
                label = { Text("On Sale") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (sortedResults.isNotEmpty()) {
            // Best deal highlight
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                val best = sortedResults.minByOrNull { it.pricePerUnit ?: Double.MAX_VALUE }
                best?.let {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("🏆 Best Value", style = MaterialTheme.typography.labelLarge)
                        Text("${it.name} at ${it.store.replaceFirstChar { c -> c.uppercase() }}: €${"%.2f".format(it.pricePerUnit)}/kg")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sortedResults) { item ->
                GroceryCard(item = item, onClick = { })
            }
        }
    }
}
