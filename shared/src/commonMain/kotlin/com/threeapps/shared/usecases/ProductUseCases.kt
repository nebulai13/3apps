package com.threeapps.shared.usecases

import com.threeapps.shared.repositories.ProductRepository
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow

class SearchProductsUseCase(private val repository: ProductRepository) {
    operator fun invoke(
        query: String,
        maxPrice: Double? = null,
        condition: String? = null,
        sources: List<String>? = null
    ): Flow<Result<ProductSearchResponse>> {
        return repository.searchProducts(query, maxPrice, condition, sources)
    }
    
    fun natural(query: String): Flow<Result<ProductSearchResponse>> {
        return repository.searchNatural(query)
    }
}

class GetPriceHistoryUseCase(private val repository: ProductRepository) {
    operator fun invoke(productId: String): Flow<Result<List<PricePoint>>> {
        return repository.getPriceHistory(productId)
    }
}
