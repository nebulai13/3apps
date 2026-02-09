package com.threeapps.backend.routes

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.koin.ktor.ext.inject
import kotlinx.serialization.Serializable
import com.threeapps.backend.services.api.GooglePlacesService
import com.threeapps.backend.repositories.LocationRepository
import java.time.LocalDateTime
import java.time.DayOfWeek

@Serializable
data class LocationSearchRequest(
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int = 5000,
    val categories: List<String>? = null, // grocery, hardware, fastfood, tobacco, pharmacy, etc
    val openNow: Boolean = true,
    val limit: Int = 50
)

@Serializable
data class LocationResponse(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val category: String,
    val distanceMeters: Int?,
    val isOpen: Boolean,
    val opensAt: String?,
    val closesAt: String?,
    val phone: String?,
    val website: String?
)

@Serializable
data class LocationSearchResponse(
    val latitude: Double,
    val longitude: Double,
    val radius: Int,
    val totalResults: Int,
    val locations: List<LocationResponse>
)

fun Application.locationRoutes() {
    val googlePlacesService by inject<GooglePlacesService>()
    val locationRepository by inject<LocationRepository>()

    routing {
        route("/api/locations") {
            post("/search") {
                val request = call.receive<LocationSearchRequest>()
                
                val locations = googlePlacesService.searchNearby(
                    latitude = request.latitude,
                    longitude = request.longitude,
                    radiusMeters = request.radiusMeters,
                    categories = request.categories
                )

                val now = LocalDateTime.now()
                val filteredLocations = if (request.openNow) {
                    locations.filter { isLocationOpen(it, now) }
                } else {
                    locations
                }

                val responses = filteredLocations.take(request.limit).map { location ->
                    location.toResponse(
                        distance = calculateDistance(
                            request.latitude, request.longitude,
                            location.latitude, location.longitude
                        ),
                        now = now
                    )
                }

                call.respond(LocationSearchResponse(
                    latitude = request.latitude,
                    longitude = request.longitude,
                    radius = request.radiusMeters,
                    totalResults = responses.size,
                    locations = responses.sortedBy { it.distanceMeters }
                ))
            }

            get("/categories") {
                call.respond(listOf(
                    mapOf("id" to "grocery", "name" to "Supermarkets", "icon" to "shopping_cart"),
                    mapOf("id" to "hardware", "name" to "Hardware Stores", "icon" to "build"),
                    mapOf("id" to "fastfood", "name" to "Fast Food", "icon" to "fastfood"),
                    mapOf("id" to "tobacco", "name" to "Tobacco/Trafik", "icon" to "store"),
                    mapOf("id" to "pharmacy", "name" to "Pharmacies", "icon" to "local_pharmacy"),
                    mapOf("id" to "gas_station", "name" to "Gas Stations", "icon" to "local_gas_station"),
                    mapOf("id" to "restaurant", "name" to "Restaurants", "icon" to "restaurant"),
                    mapOf("id" to "cafe", "name" to "Cafes", "icon" to "local_cafe"),
                    mapOf("id" to "bakery", "name" to "Bakeries", "icon" to "bakery_dining")
                ))
            }

            get("/{id}") {
                val id = call.parameters["id"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest, mapOf("error" to "Missing location ID")
                )
                
                val location = locationRepository.findById(id)
                if (location != null) {
                    call.respond(location.toResponse(null, LocalDateTime.now()))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Location not found"))
                }
            }
        }
    }
}

private fun isLocationOpen(location: com.threeapps.backend.models.Location, now: LocalDateTime): Boolean {
    val dayOfWeek = now.dayOfWeek
    val (openTime, closeTime) = when (dayOfWeek) {
        DayOfWeek.MONDAY -> Pair(location.mondayOpen, location.mondayClose)
        DayOfWeek.TUESDAY -> Pair(location.tuesdayOpen, location.tuesdayClose)
        DayOfWeek.WEDNESDAY -> Pair(location.wednesdayOpen, location.wednesdayClose)
        DayOfWeek.THURSDAY -> Pair(location.thursdayOpen, location.thursdayClose)
        DayOfWeek.FRIDAY -> Pair(location.fridayOpen, location.fridayClose)
        DayOfWeek.SATURDAY -> Pair(location.saturdayOpen, location.saturdayClose)
        DayOfWeek.SUNDAY -> Pair(location.sundayOpen, location.sundayClose)
    }
    
    if (openTime == null || closeTime == null) return false
    
    val currentTime = "%02d:%02d".format(now.hour, now.minute)
    return currentTime >= openTime && currentTime <= closeTime
}

private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
    val r = 6371000 // Earth radius in meters
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return (r * c).toInt()
}

private fun com.threeapps.backend.models.Location.toResponse(distance: Int?, now: LocalDateTime): LocationResponse {
    val dayOfWeek = now.dayOfWeek
    val (openTime, closeTime) = when (dayOfWeek) {
        DayOfWeek.MONDAY -> Pair(mondayOpen, mondayClose)
        DayOfWeek.TUESDAY -> Pair(tuesdayOpen, tuesdayClose)
        DayOfWeek.WEDNESDAY -> Pair(wednesdayOpen, wednesdayClose)
        DayOfWeek.THURSDAY -> Pair(thursdayOpen, thursdayClose)
        DayOfWeek.FRIDAY -> Pair(fridayOpen, fridayClose)
        DayOfWeek.SATURDAY -> Pair(saturdayOpen, saturdayClose)
        DayOfWeek.SUNDAY -> Pair(sundayOpen, sundayClose)
    }
    
    val currentTime = "%02d:%02d".format(now.hour, now.minute)
    val isOpen = openTime != null && closeTime != null && currentTime >= openTime && currentTime <= closeTime
    
    return LocationResponse(
        id = id,
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        category = category,
        distanceMeters = distance,
        isOpen = isOpen,
        opensAt = openTime,
        closesAt = closeTime,
        phone = phone,
        website = website
    )
}
