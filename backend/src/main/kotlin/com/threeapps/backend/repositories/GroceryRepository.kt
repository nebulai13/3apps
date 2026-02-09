package com.threeapps.backend.repositories

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import com.threeapps.backend.models.GroceryItems
import com.threeapps.backend.models.GroceryItem

class GroceryRepository {
    fun save(item: GroceryItem) {
        transaction {
            GroceryItems.insert {
                it[id] = item.id
                it[name] = item.name
                it[brand] = item.brand
                it[price] = item.price
                it[pricePerUnit] = item.pricePerUnit
                it[unit] = item.unit
                it[quantity] = item.quantity
                it[imageUrl] = item.imageUrl
                it[url] = item.url
                it[store] = item.store
                it[category] = item.category
                it[available] = item.available
                it[isOnSale] = item.isOnSale
                it[originalPrice] = item.originalPrice
            }
        }
    }
    
    fun findById(id: String): GroceryItem? {
        return transaction {
            GroceryItems.selectAll().where { GroceryItems.id eq id }
                .map { it.toGroceryItem() }
                .firstOrNull()
        }
    }
    
    fun search(query: String, limit: Int = 50): List<GroceryItem> {
        return transaction {
            GroceryItems.selectAll()
                .where { GroceryItems.name.lowerCase() like "%${query.lowercase()}%" }
                .limit(limit)
                .map { it.toGroceryItem() }
        }
    }
    
    fun findByStore(store: String, limit: Int = 50): List<GroceryItem> {
        return transaction {
            GroceryItems.selectAll()
                .where { GroceryItems.store eq store }
                .limit(limit)
                .map { it.toGroceryItem() }
        }
    }
    
    fun findOnSale(limit: Int = 50): List<GroceryItem> {
        return transaction {
            GroceryItems.selectAll()
                .where { GroceryItems.isOnSale eq true }
                .limit(limit)
                .map { it.toGroceryItem() }
        }
    }
    
    private fun ResultRow.toGroceryItem() = GroceryItem(
        id = this[GroceryItems.id],
        name = this[GroceryItems.name],
        brand = this[GroceryItems.brand],
        price = this[GroceryItems.price],
        pricePerUnit = this[GroceryItems.pricePerUnit],
        unit = this[GroceryItems.unit],
        quantity = this[GroceryItems.quantity],
        imageUrl = this[GroceryItems.imageUrl],
        url = this[GroceryItems.url],
        store = this[GroceryItems.store],
        category = this[GroceryItems.category],
        available = this[GroceryItems.available],
        isOnSale = this[GroceryItems.isOnSale],
        originalPrice = this[GroceryItems.originalPrice]
    )
}
