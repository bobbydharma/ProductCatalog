package com.example.product.data.repository

import com.example.network.api.ProductApiService
import com.example.network.model.ProductListResponse
import com.example.product.data.mapper.toDomain
import com.example.product.domain.model.ProductDomainModel
import com.example.product.domain.model.ProductListDomainModel
import com.example.product.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val apiService: ProductApiService
) : ProductRepository {
    override suspend fun getProducts(): Result<ProductListDomainModel> {
        return try {
            val response = apiService.getProducts().toDomain()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
