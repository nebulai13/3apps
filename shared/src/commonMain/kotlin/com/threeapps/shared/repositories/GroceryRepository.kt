package com.threeapps.shared.repositories

import com.threeapps.shared.network.GroceryApi
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GroceryRepository(private val api: GroceryApi) {
    fun searchGroceries(
        query: String,
        maxPricePerUnit: Double? = null,
        unit: String? = null,
        stores: List<String>? = null,
        onSaleOnly: Boolean = false
    ): Flow<Result<GrocerySearchResponse>> = flow {
        try {
            val response = api.search(
                query = query,
                maxPricePerUnit = maxPricePerUnit,
                unit = unit,
                stores = stores,
                onSaleOnly = onSaleOnly
            )
            emit(Result.success(response))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun compareProduct(product: String): Flow<Result<Map<String, List<GroceryItem>>>> = flow {
        try {
            val comparison = api.compare(product)
            emit(Result.success(comparison))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getStores(): Flow<Result<List<Map<String, String>>>> = flow {
        try {
            val stores = api.getStores()
            emit(Result.success(stores))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
