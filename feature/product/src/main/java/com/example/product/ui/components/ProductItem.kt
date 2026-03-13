package com.example.product.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.product.domain.model.ProductDomainModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductItem(
    product: ProductDomainModel,
    quantity: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = product.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = Color(0xFF383D43),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatPrice(product.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF888D93)
            )
        }

        Row(
            modifier = Modifier
                .background(Color(0xFFF6F6F6), RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CounterActionBox(
                text = "−",
                enabled = quantity > 0,
                onClick = onDecrease
            )


            Text(
                text = quantity.toString(),
                modifier = Modifier.width(42.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1A1A1A),
                textAlign = TextAlign.Center
            )


            CounterActionBox(
                text = "+",
                enabled = quantity < product.stock,
                onClick = onIncrease
            )
        }
    }
}

@Composable
private fun CounterActionBox(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (enabled) Color(0xFF3E4347) else Color(0xFFD1D5D8)

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(y = if (text == "−") (-1).dp else 0.dp)
        )
    }
}

private fun formatPrice(price: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp. ${formatter.format(price)}"
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun ProductItemPreview() {
    Column {
        ProductItem(
            product = ProductDomainModel(1, "iPhone 9", 370000.0, 10, brand = "Apple", category = "Smartphone"),
            quantity = 0,
            onIncrease = {},
            onDecrease = {}
        )
        ProductItem(
            product = ProductDomainModel(2, "iPhone X", 250000.0, 10, brand = "Apple", category = "Smartphone"),
            quantity = 0,
            onIncrease = {},
            onDecrease = {}
        )
        ProductItem(
            product = ProductDomainModel(3, "iPhone 13", 235000.0, 10, brand = "Apple", category = "Smartphone"),
            quantity = 0,
            onIncrease = {},
            onDecrease = {}
        )
    }
}
