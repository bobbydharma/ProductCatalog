package com.example.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductListResponse(
    @SerialName("products")
    val products: List<ProductResponse>? = null,
    @SerialName("total")
    val total: Int? = null,
    @SerialName("skip")
    val skip: Int? = null,
    @SerialName("limit")
    val limit: Int? = null
)

@Serializable
data class ProductResponse(
    @SerialName("id")
    val id: Int? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("price")
    val price: Double? = null,
    @SerialName("stock")
    val stock: Int? = null,
    @SerialName("thumbnail")
    val thumbnail: String? = null,
    @SerialName("brand")
    val brand: String? = null,
    @SerialName("category")
    val category: String? = null
)
