package com.threeapps.backend.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import com.threeapps.backend.models.*

fun Application.configureDatabase() {
    val config = HikariConfig().apply {
        jdbcUrl = environment.config.propertyOrNull("database.url")?.getString()
            ?: "jdbc:postgresql://localhost:5432/threeapps"
        driverClassName = "org.postgresql.Driver"
        username = environment.config.propertyOrNull("database.user")?.getString() ?: "postgres"
        password = environment.config.propertyOrNull("database.password")?.getString() ?: "postgres"
        maximumPoolSize = 10
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
    }

    val dataSource = HikariDataSource(config)
    Database.connect(dataSource)

    transaction {
        SchemaUtils.create(
            Users,
            Products,
            GroceryItems,
            Locations,
            PriceHistory,
            SearchQueries,
            Watchlist
        )
    }
}
