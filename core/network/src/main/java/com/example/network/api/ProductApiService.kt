package com.example.network.api

import com.example.network.model.ProductListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApiService {
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 100
    ): ProductListResponse
}