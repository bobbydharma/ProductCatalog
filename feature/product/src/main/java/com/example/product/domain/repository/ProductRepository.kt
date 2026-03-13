package com.example.product.domain.repository

import com.example.product.domain.model.ProductListDomainModel

interface ProductRepository {
    suspend fun getProducts(): Result<ProductListDomainModel>
}