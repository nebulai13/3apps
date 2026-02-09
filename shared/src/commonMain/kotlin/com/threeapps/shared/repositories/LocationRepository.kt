package com.threeapps.shared.repositories

import com.threeapps.shared.network.LocationApi
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class LocationRepository(private val api: LocationApi) {
    fun searchLocations(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 5000,
        categories: List<String>? = null,
        openNow: Boolean = true
    ): Flow<Result<LocationSearchResponse>> = flow {
        try {
            val response = api.search(
                latitude = latitude,
                longitude = longitude,
                radiusMeters = radiusMeters,
                categories = categories,
                openNow = openNow
            )
            emit(Result.success(response))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getCategories(): Flow<Result<List<Map<String, String>>>> = flow {
        try {
            val categories = api.getCategories()
            emit(Result.success(categories))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getLocation(id: String): Flow<Result<Location>> = flow {
        try {
            val location = api.getLocation(id)
            emit(Result.success(location))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
