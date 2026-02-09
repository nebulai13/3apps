package com.threeapps.shared.usecases

import com.threeapps.shared.repositories.LocationRepository
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow

class FindOpenPlacesUseCase(private val repository: LocationRepository) {
    operator fun invoke(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 5000,
        categories: List<String>? = null
    ): Flow<Result<LocationSearchResponse>> {
        return repository.searchLocations(latitude, longitude, radiusMeters, categories, openNow = true)
    }
}

class SearchLocationsUseCase(private val repository: LocationRepository) {
    operator fun invoke(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 5000,
        categories: List<String>? = null,
        openNow: Boolean = true
    ): Flow<Result<LocationSearchResponse>> {
        return repository.searchLocations(latitude, longitude, radiusMeters, categories, openNow)
    }
}
