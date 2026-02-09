package com.threeapps.shared.usecases

import com.threeapps.shared.repositories.GroceryRepository
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow

class SearchGroceriesUseCase(private val repository: GroceryRepository) {
    operator fun invoke(
        query: String,
        maxPricePerUnit: Double? = null,
        unit: String? = null,
        stores: List<String>? = null,
        onSaleOnly: Boolean = false
    ): Flow<Result<GrocerySearchResponse>> {
        return repository.searchGroceries(query, maxPricePerUnit, unit, stores, onSaleOnly)
    }
}

class CompareGroceriesUseCase(private val repository: GroceryRepository) {
    operator fun invoke(product: String): Flow<Result<Map<String, List<GroceryItem>>>> {
        return repository.compareProduct(product)
    }
}
