package com.example.product.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.product.ui.ProductIntent
import com.example.product.ui.ProductUiState
import com.example.product.ui.ProductViewModel
import com.example.product.ui.components.Footer
import com.example.product.ui.components.Header
import com.example.product.ui.components.Loader
import com.example.product.ui.components.Popup
import com.example.product.ui.components.ProductItem
import com.example.product.ui.components.SortMenu

@Composable
fun ProductListRoute(
    viewModel: ProductViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ProductListScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ProductListScreen(
    uiState: ProductUiState,
    onIntent: (ProductIntent) -> Unit
) {
    val productCount = (uiState as? ProductUiState.Success)?.products?.size

    Scaffold(
        topBar = {
            Header(productCount = productCount)
        },
        bottomBar = {
            if (uiState is ProductUiState.Success) {
                Footer(
                    total = uiState.total,
                    onCheckout = { onIntent(ProductIntent.Checkout) },
                    onReset = { onIntent(ProductIntent.Reset) }
                )
            }
        },
        containerColor = Color(0xFFF8F8F8)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is ProductUiState.Loading -> {
                    Loader()
                }

                is ProductUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Error: ${uiState.message}",
                            color = Color(0xFFCC0000),
                            fontSize = 14.sp
                        )
                    }
                }

                is ProductUiState.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            SortMenu(
                                currentSort = uiState.sortOrder,
                                isOpen = uiState.isSortMenuOpen,
                                onToggle = { onIntent(ProductIntent.ToggleSortMenu) },
                                onSortSelected = { order -> onIntent(ProductIntent.Sort(order)) }
                            )
                            HorizontalDivider(color = Color(0xFFEEEEEE))
                        }
                        items(
                            items = uiState.products,
                            key = { it.id }
                        ) { product ->
                            val quantity = uiState.quantities[product.id] ?: 0
                            ProductItem(
                                product = product,
                                quantity = quantity,
                                onIncrease = { onIntent(ProductIntent.IncreaseQuantity(product.id)) },
                                onDecrease = { onIntent(ProductIntent.DecreaseQuantity(product.id)) }
                            )
                        }
                    }

                    if (uiState.showCheckoutPopup) {
                        Popup(
                            cartItems = uiState.cartItemsAll,
                            total = uiState.total,
                            onClose = { onIntent(ProductIntent.ClosePopupAndReset) }
                        )
                    }
                }
            }
        }
    }
}
