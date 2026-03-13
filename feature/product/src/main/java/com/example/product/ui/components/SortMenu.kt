package com.example.product.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.product.R
import com.example.product.domain.SortOrder

@Composable
fun SortMenu(
    currentSort: SortOrder,
    isOpen: Boolean,
    onToggle: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    val sortLabel = when (currentSort) {
        SortOrder.DEFAULT -> "Default"
        SortOrder.HIGHEST_PRICE -> "Highest Price"
        SortOrder.LOWEST_PRICE -> "Lowest Price"
        SortOrder.NAME -> "Name"
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.icon_sort),
                    contentDescription = "Sort",
                )
                Text(
                    text = "Sort By:",
                    fontSize = 14.sp,
                    color = Color(0xFF555555),
                    fontWeight = FontWeight.Normal
                )
            }

            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF6F6F6))
                        .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(6.dp))
                        .clickable { onToggle() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = sortLabel,
                        fontSize = 14.sp,
                        color = Color(0xFF1A1A1A),
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Open sort menu",
                        tint = Color(0xFF1A1A1A),
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = isOpen,
                    onDismissRequest = { onToggle() },
                    modifier = Modifier.background(Color.White)
                ) {
                    SortOrder.entries.forEach { option ->
                        val label = when (option) {
                            SortOrder.DEFAULT -> "Default"
                            SortOrder.HIGHEST_PRICE -> "Highest Price"
                            SortOrder.LOWEST_PRICE -> "Lowest Price"
                            SortOrder.NAME -> "Name"
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontSize = 14.sp,
                                    color = if (option == currentSort) Color(0xFFCE123C) else Color(0xFF1A1A1A), // Menggunakan warna merah header untuk item yang dipilih
                                    fontWeight = if (option == currentSort) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                onSortSelected(option)
                                onToggle()
                            }
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 1.dp,
            color = Color(0xFFEEEEEE)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun SortMenuPreview() {
    Column {
        SortMenu(
            currentSort = SortOrder.DEFAULT,
            isOpen = false,
            onToggle = {},
            onSortSelected = {}
        )
    }
}
