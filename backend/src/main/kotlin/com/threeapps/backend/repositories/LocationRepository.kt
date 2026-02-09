package com.threeapps.backend.repositories

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import com.threeapps.backend.models.Locations
import com.threeapps.backend.models.Location

class LocationRepository {
    fun save(location: Location) {
        transaction {
            Locations.insert {
                it[id] = location.id
                it[placeId] = location.placeId
                it[name] = location.name
                it[address] = location.address
                it[latitude] = location.latitude
                it[longitude] = location.longitude
                it[category] = location.category
                it[phone] = location.phone
                it[website] = location.website
                it[mondayOpen] = location.mondayOpen
                it[mondayClose] = location.mondayClose
                it[tuesdayOpen] = location.tuesdayOpen
                it[tuesdayClose] = location.tuesdayClose
                it[wednesdayOpen] = location.wednesdayOpen
                it[wednesdayClose] = location.wednesdayClose
                it[thursdayOpen] = location.thursdayOpen
                it[thursdayClose] = location.thursdayClose
                it[fridayOpen] = location.fridayOpen
                it[fridayClose] = location.fridayClose
                it[saturdayOpen] = location.saturdayOpen
                it[saturdayClose] = location.saturdayClose
                it[sundayOpen] = location.sundayOpen
                it[sundayClose] = location.sundayClose
            }
        }
    }
    
    fun findById(id: String): Location? {
        return transaction {
            Locations.selectAll().where { Locations.id eq id }
                .map { it.toLocation() }
                .firstOrNull()
        }
    }
    
    fun findByCategory(category: String, limit: Int = 50): List<Location> {
        return transaction {
            Locations.selectAll()
                .where { Locations.category eq category }
                .limit(limit)
                .map { it.toLocation() }
        }
    }
    
    fun findNearby(latitude: Double, longitude: Double, radiusKm: Double = 5.0): List<Location> {
        return transaction {
            Locations.selectAll().map { it.toLocation() }
        }.filter { location ->
            calculateDistance(latitude, longitude, location.latitude, location.longitude) <= radiusKm * 1000
        }
    }
    
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }
    
    private fun ResultRow.toLocation() = Location(
        id = this[Locations.id],
        placeId = this[Locations.placeId],
        name = this[Locations.name],
        address = this[Locations.address],
        latitude = this[Locations.latitude],
        longitude = this[Locations.longitude],
        category = this[Locations.category],
        phone = this[Locations.phone],
        website = this[Locations.website],
        mondayOpen = this[Locations.mondayOpen],
        mondayClose = this[Locations.mondayClose],
        tuesdayOpen = this[Locations.tuesdayOpen],
        tuesdayClose = this[Locations.tuesdayClose],
        wednesdayOpen = this[Locations.wednesdayOpen],
        wednesdayClose = this[Locations.wednesdayClose],
        thursdayOpen = this[Locations.thursdayOpen],
        thursdayClose = this[Locations.thursdayClose],
        fridayOpen = this[Locations.fridayOpen],
        fridayClose = this[Locations.fridayClose],
        saturdayOpen = this[Locations.saturdayOpen],
        saturdayClose = this[Locations.saturdayClose],
        sundayOpen = this[Locations.sundayOpen],
        sundayClose = this[Locations.sundayClose]
    )
}
