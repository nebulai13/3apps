package com.threeapps.backend.services.api

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import com.threeapps.backend.models.Location
import java.util.UUID

class GooglePlacesService {
    private val client = HttpClient(CIO) {
        engine {
            requestTimeout = 15000
        }
    }
    
    private val apiKey = System.getenv("GOOGLE_PLACES_API_KEY") ?: ""

    suspend fun searchNearby(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int,
        categories: List<String>? = null
    ): List<Location> {
        return withContext(Dispatchers.IO) {
            try {
                if (apiKey.isBlank()) {
                    return@withContext getMockLocations(latitude, longitude)
                }
                
                val types = categories?.joinToString("|") ?: "supermarket|hardware_store|restaurant|cafe"
                val url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                    "?location=$latitude,$longitude" +
                    "&radius=$radiusMeters" +
                    "&type=$types" +
                    "&key=$apiKey"
                
                val response: HttpResponse = client.get(url)
                val json = Json.parseToJsonElement(response.bodyAsText())
                
                json.jsonObject["results"]?.jsonArray?.mapNotNull { result ->
                    try {
                        val obj = result.jsonObject
                        val loc = obj["geometry"]?.jsonObject?.get("location")?.jsonObject
                        
                        Location(
                            id = UUID.randomUUID().toString(),
                            placeId = obj["place_id"]?.jsonPrimitive?.content,
                            name = obj["name"]?.jsonPrimitive?.content ?: "",
                            address = obj["vicinity"]?.jsonPrimitive?.content ?: "",
                            latitude = loc?.get("lat")?.jsonPrimitive?.double ?: 0.0,
                            longitude = loc?.get("lng")?.jsonPrimitive?.double ?: 0.0,
                            category = mapCategory(obj["types"]?.jsonArray),
                            phone = null,
                            website = null
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
            } catch (e: Exception) {
                getMockLocations(latitude, longitude)
            }
        }
    }
    
    private fun mapCategory(types: JsonArray?): String {
        val typeList = types?.map { it.jsonPrimitive.content } ?: emptyList()
        return when {
            "supermarket" in typeList || "grocery_or_supermarket" in typeList -> "grocery"
            "hardware_store" in typeList -> "hardware"
            "restaurant" in typeList -> "restaurant"
            "cafe" in typeList -> "cafe"
            "pharmacy" in typeList -> "pharmacy"
            "gas_station" in typeList -> "gas_station"
            "bakery" in typeList -> "bakery"
            else -> "other"
        }
    }
    
    private fun getMockLocations(latitude: Double, longitude: Double): List<Location> {
        return listOf(
            Location(
                id = UUID.randomUUID().toString(),
                name = "Billa",
                address = "Hauptstraße 1, Wien",
                latitude = latitude + 0.001,
                longitude = longitude + 0.001,
                category = "grocery",
                mondayOpen = "07:00", mondayClose = "20:00",
                tuesdayOpen = "07:00", tuesdayClose = "20:00",
                wednesdayOpen = "07:00", wednesdayClose = "20:00",
                thursdayOpen = "07:00", thursdayClose = "20:00",
                fridayOpen = "07:00", fridayClose = "20:00",
                saturdayOpen = "07:30", saturdayClose = "18:00",
                sundayOpen = null, sundayClose = null
            ),
            Location(
                id = UUID.randomUUID().toString(),
                name = "Spar",
                address = "Mariahilfer Straße 50, Wien",
                latitude = latitude + 0.002,
                longitude = longitude - 0.001,
                category = "grocery",
                mondayOpen = "07:30", mondayClose = "19:30",
                tuesdayOpen = "07:30", tuesdayClose = "19:30",
                wednesdayOpen = "07:30", wednesdayClose = "19:30",
                thursdayOpen = "07:30", thursdayClose = "19:30",
                fridayOpen = "07:30", fridayClose = "19:30",
                saturdayOpen = "07:30", saturdayClose = "18:00",
                sundayOpen = null, sundayClose = null
            ),
            Location(
                id = UUID.randomUUID().toString(),
                name = "OBI",
                address = "Industriestraße 10, Wien",
                latitude = latitude - 0.003,
                longitude = longitude + 0.002,
                category = "hardware",
                mondayOpen = "08:00", mondayClose = "19:00",
                tuesdayOpen = "08:00", tuesdayClose = "19:00",
                wednesdayOpen = "08:00", wednesdayClose = "19:00",
                thursdayOpen = "08:00", thursdayClose = "19:00",
                fridayOpen = "08:00", fridayClose = "19:00",
                saturdayOpen = "08:00", saturdayClose = "18:00",
                sundayOpen = null, sundayClose = null
            )
        )
    }
}
