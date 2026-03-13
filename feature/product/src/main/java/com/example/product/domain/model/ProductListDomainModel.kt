package com.example.product.domain.model

data class ProductListDomainModel(
    val products: List<ProductDomainModel>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

data class ProductDomainModel(
    val id: Int,
    val title: String,
    val price: Double,
    val stock: Int,
    val brand: String,
    val category: String
)