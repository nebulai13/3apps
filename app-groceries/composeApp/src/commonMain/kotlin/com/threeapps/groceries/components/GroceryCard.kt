package com.threeapps.groceries.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.threeapps.shared.models.GroceryItem
import com.threeapps.groceries.theme.GroceryColors

@Composable
fun GroceryCard(
    item: GroceryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Store badge
            val storeColor = when (item.store) {
                "billa" -> GroceryColors.Billa
                "spar" -> GroceryColors.Spar
                "hofer" -> GroceryColors.Hofer
                "lidl" -> GroceryColors.Lidl
                else -> MaterialTheme.colorScheme.primary
            }

            Box(
                modifier = Modifier.size(60.dp).background(storeColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.store.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = storeColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (item.isOnSale) {
                    Text(
                        "SALE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.background(GroceryColors.OnSale, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                }

                Text(
                    item.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                item.brand?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "€${"%.2f".format(item.price)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.isOnSale) GroceryColors.OnSale else MaterialTheme.colorScheme.primary
                    )

                    if (item.isOnSale && item.originalPrice != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "€${"%.2f".format(item.originalPrice)}",
                            style = MaterialTheme.typography.bodySmall,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item.pricePerUnit?.let { ppu ->
                    Text(
                        "€${"%.2f".format(ppu)}/${item.unit ?: "kg"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
