package com.threeapps.groceries.screens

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

data class ShoppingListItem(
    val id: String,
    val name: String,
    val quantity: String,
    val isChecked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen() {
    var items by remember { mutableStateOf(listOf(
        ShoppingListItem("1", "Milch", "2L"),
        ShoppingListItem("2", "Brot", "1"),
        ShoppingListItem("3", "Butter", "250g"),
        ShoppingListItem("4", "Eier", "10 Stk")
    )) }
    var newItemName by remember { mutableStateOf("") }
    var newItemQuantity by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Shopping List") },
            actions = {
                IconButton(onClick = { items = items.filter { !it.isChecked } }) {
                    Icon(Icons.Default.Delete, "Clear checked")
                }
            }
        )

        // Add item section
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newItemName,
                onValueChange = { newItemName = it },
                placeholder = { Text("Item name") },
                modifier = Modifier.weight(2f),
                singleLine = true
            )
            OutlinedTextField(
                value = newItemQuantity,
                onValueChange = { newItemQuantity = it },
                placeholder = { Text("Qty") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(
                onClick = {
                    if (newItemName.isNotBlank()) {
                        items = items + ShoppingListItem(
                            id = System.currentTimeMillis().toString(),
                            name = newItemName,
                            quantity = newItemQuantity.ifBlank { "1" }
                        )
                        newItemName = ""
                        newItemQuantity = ""
                    }
                }
            ) {
                Icon(Icons.Default.Add, "Add")
            }
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.List, null, Modifier.size(64.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Text("Your shopping list is empty")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isChecked,
                                onCheckedChange = { checked ->
                                    items = items.map { if (it.id == item.id) it.copy(isChecked = checked) else it }
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (item.isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(item.quantity, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { items = items.filter { it.id != item.id } }) {
                                Icon(Icons.Default.Clear, "Remove")
                            }
                        }
                    }
                }
            }
        }
    }
}
