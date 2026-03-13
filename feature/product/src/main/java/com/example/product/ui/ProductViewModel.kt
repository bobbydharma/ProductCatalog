package com.example.product.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.product.domain.GetProductListUseCase
import com.example.product.domain.SortOrder
import com.example.product.domain.model.ProductDomainModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val getProductListUseCase: GetProductListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {
        fetchProducts()
    }

    fun onIntent(intent: ProductIntent) {
        when (intent) {
            is ProductIntent.IncreaseQuantity -> handleIncreaseQuantity(intent.productId)
            is ProductIntent.DecreaseQuantity -> handleDecreaseQuantity(intent.productId)
            is ProductIntent.Sort -> handleSort(intent.order)
            is ProductIntent.ToggleSortMenu -> handleToggleSortMenu()
            is ProductIntent.Checkout -> handleCheckout()
            is ProductIntent.ClosePopupAndReset -> handleClosePopupAndReset()
            is ProductIntent.Reset -> handleReset()
        }
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            _uiState.update { ProductUiState.Loading }
            getProductListUseCase().fold(
                onSuccess = { productList ->
                    _uiState.update {
                        ProductUiState.Success(
                            products = productList.products,
                            originalProducts = productList.products,
                            quantities = emptyMap(),
                            sortOrder = SortOrder.DEFAULT,
                            isSortMenuOpen = false,
                            showCheckoutPopup = false,
                            total = 0.0
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        ProductUiState.Error(message = error.message ?: "Unknown error occurred")
                    }
                }
            )
        }
    }

    private fun handleIncreaseQuantity(productId: Int) {
        val state = _uiState.value as? ProductUiState.Success ?: return
        val product = state.originalProducts.find { it.id == productId } ?: return
        val currentQty = state.quantities[productId] ?: 0
        if (currentQty >= product.stock) return

        val newQuantities = state.quantities.toMutableMap().apply { put(productId, currentQty + 1) }
        _uiState.update {
            state.copy(
                quantities = newQuantities,
                total = calculateTotal(state.originalProducts, newQuantities),
                isSortMenuOpen = false
            )
        }
    }

    private fun handleDecreaseQuantity(productId: Int) {
        val state = _uiState.value as? ProductUiState.Success ?: return
        val currentQty = state.quantities[productId] ?: 0
        if (currentQty <= 0) return

        val newQuantities = state.quantities.toMutableMap().apply { put(productId, currentQty - 1) }
        _uiState.update {
            state.copy(
                quantities = newQuantities,
                total = calculateTotal(state.originalProducts, newQuantities),
                isSortMenuOpen = false
            )
        }
    }

    private fun handleSort(sortOrder: SortOrder) {
        val state = _uiState.value as? ProductUiState.Success ?: return
        val sortedProducts = when (sortOrder) {
            SortOrder.DEFAULT -> state.originalProducts
            SortOrder.HIGHEST_PRICE -> state.originalProducts.sortedByDescending { it.price }
            SortOrder.LOWEST_PRICE -> state.originalProducts.sortedBy { it.price }
            SortOrder.NAME -> state.originalProducts.sortedBy { it.title.lowercase() }
        }
        _uiState.update {
            state.copy(
                products = sortedProducts,
                sortOrder = sortOrder,
                isSortMenuOpen = false
            )
        }
    }

    private fun handleToggleSortMenu() {
        val state = _uiState.value as? ProductUiState.Success ?: return
        _uiState.update {
            state.copy(isSortMenuOpen = !state.isSortMenuOpen)
        }
    }

    private fun handleCheckout() {
        val state = _uiState.value as? ProductUiState.Success ?: return
        if (state.total <= 0) return
        _uiState.update {
            state.copy(
                showCheckoutPopup = true,
                isSortMenuOpen = false
            )
        }
    }

    private fun handleClosePopupAndReset() {
        val state = _uiState.value as? ProductUiState.Success ?: return
        _uiState.update {
            state.copy(
                quantities = emptyMap(),
                total = 0.0,
                showCheckoutPopup = false,
                isSortMenuOpen = false
            )
        }
    }

    private fun handleReset() {
        val state = _uiState.value as? ProductUiState.Success ?: return
        _uiState.update {
            state.copy(
                quantities = emptyMap(),
                total = 0.0,
                isSortMenuOpen = false
            )
        }
    }

    private fun calculateTotal(
        products: List<ProductDomainModel>,
        quantities: Map<Int, Int>
    ): Double {
        return products.sumOf { product ->
            val qty = quantities[product.id] ?: 0
            product.price * qty
        }
    }
}
