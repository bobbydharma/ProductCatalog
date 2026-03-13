package com.example.product.domain

import com.example.product.domain.model.ProductListDomainModel
import com.example.product.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductListUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Result<ProductListDomainModel> {
        return repository.getProducts()
    }
}