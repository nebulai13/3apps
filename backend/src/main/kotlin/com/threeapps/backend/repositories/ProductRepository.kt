package com.threeapps.backend.repositories

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import com.threeapps.backend.models.Products
import com.threeapps.backend.models.PriceHistory
import com.threeapps.backend.models.Product
import com.threeapps.backend.models.PricePoint
import java.util.UUID

class ProductRepository {
    fun save(product: Product) {
        transaction {
            Products.insert {
                it[id] = product.id
                it[externalId] = product.externalId
                it[title] = product.title
                it[description] = product.description
                it[price] = product.price
                it[currency] = product.currency
                it[imageUrl] = product.imageUrl
                it[url] = product.url
                it[source] = product.source
                it[condition] = product.condition
                it[category] = product.category
                it[location] = product.location
                it[available] = product.available
            }
        }
    }
    
    fun findById(id: String): Product? {
        return transaction {
            Products.selectAll().where { Products.id eq id }
                .map { it.toProduct() }
                .firstOrNull()
        }
    }
    
    fun search(query: String, limit: Int = 50): List<Product> {
        return transaction {
            Products.selectAll()
                .where { Products.title.lowerCase() like "%${query.lowercase()}%" }
                .limit(limit)
                .map { it.toProduct() }
        }
    }
    
    fun getPriceHistory(productId: String): List<PricePoint> {
        return transaction {
            PriceHistory.selectAll()
                .where { PriceHistory.productId eq productId }
                .orderBy(PriceHistory.recordedAt, SortOrder.ASC)
                .map { 
                    PricePoint(
                        price = it[PriceHistory.price],
                        timestamp = it[PriceHistory.recordedAt].atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                    )
                }
        }
    }
    
    fun recordPrice(productId: String, price: Double) {
        transaction {
            PriceHistory.insert {
                it[id] = UUID.randomUUID().toString()
                it[PriceHistory.productId] = productId
                it[PriceHistory.price] = price
            }
        }
    }
    
    private fun ResultRow.toProduct() = Product(
        id = this[Products.id],
        externalId = this[Products.externalId],
        title = this[Products.title],
        description = this[Products.description],
        price = this[Products.price],
        currency = this[Products.currency],
        imageUrl = this[Products.imageUrl],
        url = this[Products.url],
        source = this[Products.source],
        condition = this[Products.condition],
        category = this[Products.category],
        location = this[Products.location],
        available = this[Products.available]
    )
}
