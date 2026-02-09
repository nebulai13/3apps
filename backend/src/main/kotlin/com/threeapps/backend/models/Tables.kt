package com.threeapps.backend.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object Users : Table("users") {
    val id = varchar("id", 36)
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val name = varchar("name", 255).nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

object Products : Table("products") {
    val id = varchar("id", 36)
    val externalId = varchar("external_id", 255)
    val title = varchar("title", 500)
    val description = text("description").nullable()
    val price = double("price")
    val currency = varchar("currency", 10).default("EUR")
    val imageUrl = varchar("image_url", 1000).nullable()
    val url = varchar("url", 1000)
    val source = varchar("source", 50) // willhaben, amazon, geizhals, idealo, refurbed, ebay
    val condition = varchar("condition", 20).nullable() // new, used, refurbished
    val category = varchar("category", 255).nullable()
    val location = varchar("location", 255).nullable()
    val available = bool("available").default(true)
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

object GroceryItems : Table("grocery_items") {
    val id = varchar("id", 36)
    val name = varchar("name", 255)
    val brand = varchar("brand", 255).nullable()
    val price = double("price")
    val pricePerUnit = double("price_per_unit").nullable()
    val unit = varchar("unit", 20).nullable() // kg, l, piece
    val quantity = double("quantity").nullable()
    val imageUrl = varchar("image_url", 1000).nullable()
    val url = varchar("url", 1000)
    val store = varchar("store", 50) // billa, spar, hofer, lidl
    val category = varchar("category", 255).nullable()
    val available = bool("available").default(true)
    val isOnSale = bool("is_on_sale").default(false)
    val originalPrice = double("original_price").nullable()
    val validUntil = datetime("valid_until").nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

object Locations : Table("locations") {
    val id = varchar("id", 36)
    val placeId = varchar("place_id", 255).nullable()
    val name = varchar("name", 500)
    val address = varchar("address", 500)
    val latitude = double("latitude")
    val longitude = double("longitude")
    val category = varchar("category", 100) // grocery, hardware, fastfood, tobacco, etc
    val phone = varchar("phone", 50).nullable()
    val website = varchar("website", 500).nullable()
    val mondayOpen = varchar("monday_open", 20).nullable()
    val mondayClose = varchar("monday_close", 20).nullable()
    val tuesdayOpen = varchar("tuesday_open", 20).nullable()
    val tuesdayClose = varchar("tuesday_close", 20).nullable()
    val wednesdayOpen = varchar("wednesday_open", 20).nullable()
    val wednesdayClose = varchar("wednesday_close", 20).nullable()
    val thursdayOpen = varchar("thursday_open", 20).nullable()
    val thursdayClose = varchar("thursday_close", 20).nullable()
    val fridayOpen = varchar("friday_open", 20).nullable()
    val fridayClose = varchar("friday_close", 20).nullable()
    val saturdayOpen = varchar("saturday_open", 20).nullable()
    val saturdayClose = varchar("saturday_close", 20).nullable()
    val sundayOpen = varchar("sunday_open", 20).nullable()
    val sundayClose = varchar("sunday_close", 20).nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

object PriceHistory : Table("price_history") {
    val id = varchar("id", 36)
    val productId = varchar("product_id", 36).references(Products.id).nullable()
    val groceryItemId = varchar("grocery_item_id", 36).references(GroceryItems.id).nullable()
    val price = double("price")
    val recordedAt = datetime("recorded_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

object SearchQueries : Table("search_queries") {
    val id = varchar("id", 36)
    val userId = varchar("user_id", 36).references(Users.id).nullable()
    val query = text("query")
    val appType = varchar("app_type", 20) // getmystuff, groceries, opennow
    val resultCount = integer("result_count").default(0)
    val createdAt = datetime("created_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}

object Watchlist : Table("watchlist") {
    val id = varchar("id", 36)
    val userId = varchar("user_id", 36).references(Users.id)
    val productId = varchar("product_id", 36).references(Products.id).nullable()
    val groceryItemId = varchar("grocery_item_id", 36).references(GroceryItems.id).nullable()
    val targetPrice = double("target_price").nullable()
    val notifyOnPriceDrop = bool("notify_on_price_drop").default(true)
    val createdAt = datetime("created_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}
