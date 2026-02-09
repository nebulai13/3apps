package com.threeapps.shared.repositories

import com.threeapps.shared.network.ProductApi
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProductRepository(private val api: ProductApi) {
    fun searchProducts(
        query: String,
        maxPrice: Double? = null,
        condition: String? = null,
        sources: List<String>? = null
    ): Flow<Result<ProductSearchResponse>> = flow {
        try {
            val response = api.search(
                query = query,
                maxPrice = maxPrice,
                condition = condition,
                sources = sources
            )
            emit(Result.success(response))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun searchNatural(query: String): Flow<Result<ProductSearchResponse>> = flow {
        try {
            val response = api.searchNatural(query)
            emit(Result.success(response))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getProduct(id: String): Flow<Result<Product>> = flow {
        try {
            val product = api.getProduct(id)
            emit(Result.success(product))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getPriceHistory(productId: String): Flow<Result<List<PricePoint>>> = flow {
        try {
            val history = api.getPriceHistory(productId)
            emit(Result.success(history))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
