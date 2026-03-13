package com.example.product.ui

import com.example.product.domain.SortOrder
import com.example.product.domain.model.ProductDomainModel

data class CartItem(
    val product: ProductDomainModel,
    val quantity: Int
)

sealed interface ProductIntent {
    data class IncreaseQuantity(val productId: Int) : ProductIntent
    data class DecreaseQuantity(val productId: Int) : ProductIntent
    data class Sort(val order: SortOrder) : ProductIntent
    data object ToggleSortMenu : ProductIntent
    data object Checkout : ProductIntent
    data object ClosePopupAndReset : ProductIntent
    data object Reset : ProductIntent
}

sealed interface ProductUiState {
    data object Loading : ProductUiState

    data class Success(
        val products: List<ProductDomainModel>,
        val originalProducts: List<ProductDomainModel>,
        val quantities: Map<Int, Int>,
        val sortOrder: SortOrder,
        val isSortMenuOpen: Boolean,
        val showCheckoutPopup: Boolean,
        val total: Double
    ) : ProductUiState {
        val cartItemsAll: List<CartItem>
            get() = originalProducts
                .filter { (quantities[it.id] ?: 0) > 0 }
                .map { CartItem(it, quantities[it.id] ?: 0) }
    }

    data class Error(val message: String) : ProductUiState
}
