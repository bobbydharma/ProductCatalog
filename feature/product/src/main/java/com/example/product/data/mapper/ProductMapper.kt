package com.example.product.data.mapper

import com.example.network.model.ProductResponse
import com.example.network.model.ProductListResponse
import com.example.product.domain.model.ProductDomainModel
import com.example.product.domain.model.ProductListDomainModel

internal fun ProductListResponse.toDomain(): ProductListDomainModel {
    return ProductListDomainModel(
        products = products?.map { it.toDomain() } ?: emptyList(),
        total = total ?: 0,
        skip = skip ?: 0,
        limit = limit ?: 0
    )
}

internal fun ProductResponse.toDomain(): ProductDomainModel {
    return ProductDomainModel(
        id = id ?: 0,
        title = title ?: "",
        price = price ?: 0.0,
        stock = stock ?: 0,
        brand = brand ?: "",
        category = category ?: ""
    )
}