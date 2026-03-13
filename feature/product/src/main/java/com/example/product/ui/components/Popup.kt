package com.example.product.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.product.domain.model.ProductDomainModel
import com.example.product.ui.CartItem
import java.text.NumberFormat
import java.util.Locale

@Composable
fun Popup(
    cartItems: List<CartItem>,
    total: Double,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Color.White, RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Success!",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF383D43)
            )

            Spacer(modifier = Modifier.height(12.dp))

            val totalQuantity = cartItems.sumOf { it.quantity }
            Text(
                text = "You have successfully purchase $totalQuantity products with total of ${formatPrice(total)}.\nClick close to buy another modems",
                fontSize = 15.sp,
                color = Color(0xFF383D43),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3E4347)
                )
            ) {
                Text(
                    text = "Close",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

private fun formatPrice(price: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp. ${formatter.format(price)}"
}

@Preview(showBackground = true)
@Composable
fun PopupPreview() {
    val dummyProduct1 = ProductDomainModel(
        id = 1,
        title = "iPhone 9",
        price = 370000.0,
        stock = 10,
        brand = "Apple",
        category = "Smartphone"
    )
    val dummyProduct2 = ProductDomainModel(
        id = 2,
        title = "iPhone X",
        price = 250000.0,
        stock = 10,
        brand = "Apple",
        category = "Smartphone"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Gray.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Popup(
            cartItems = listOf(
                CartItem(product = dummyProduct1, quantity = 2),
                CartItem(product = dummyProduct2, quantity = 2)
            ),
            total = 1225000.0,
            onClose = {}
        )
    }
}
