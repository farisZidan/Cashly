package com.example.ui.mapper

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class untuk mendefinisikan tampilan ikon kategori.
 */
data class CategoryMeta(
    val icon: ImageVector,
    val bgColor: Color,
    val iconColor: Color
)

/**
 * Mapper untuk mengubah kategori menjadi metadata UI (Ikon & Warna).
 */
object CategoryMapper {

    @Composable
    fun getCategoryMetadata(category: String, type: String): CategoryMeta {
        return when {
            category.contains("Food", ignoreCase = true) || category.contains("Makan", ignoreCase = true) || category.contains("Grocery", ignoreCase = true) -> {
                CategoryMeta(
                    icon = Icons.Default.ShoppingCart,
                    bgColor = Color(0xFFECEBFC),
                    iconColor = Color(0xFF6366F1)
                )
            }
            category.contains("Coffee", ignoreCase = true) || category.contains("Dining", ignoreCase = true) || category.contains("Restaurant", ignoreCase = true) -> {
                CategoryMeta(
                    icon = Icons.Default.LocalCafe,
                    bgColor = Color(0xFFFEE2E2),
                    iconColor = Color(0xFFEF4444)
                )
            }
            category.contains("Salary", ignoreCase = true) || category.contains("Gaji", ignoreCase = true) || category.contains("Pay", ignoreCase = true) || type == "INCOME" -> {
                CategoryMeta(
                    icon = Icons.Default.Payments,
                    bgColor = Color(0xFFD1FAE5),
                    iconColor = Color(0xFF10B981)
                )
            }
            category.contains("Transport", ignoreCase = true) || category.contains("Uber", ignoreCase = true) || category.contains("Trip", ignoreCase = true) -> {
                CategoryMeta(
                    icon = Icons.Default.DirectionsCar,
                    bgColor = Color(0xFFE0F2FE),
                    iconColor = Color(0xFF0EA5E9)
                )
            }
            category.contains("Bills", ignoreCase = true) || category.contains("Tagihan", ignoreCase = true) || category.contains("Utilities", ignoreCase = true) -> {
                CategoryMeta(
                    icon = Icons.Default.ElectricBolt,
                    bgColor = Color(0xFFFEF3C7),
                    iconColor = Color(0xFFD97706)
                )
            }
            category.contains("Shopping", ignoreCase = true) || category.contains("Belanja", ignoreCase = true) -> {
                CategoryMeta(
                    icon = Icons.Default.ShoppingBag,
                    bgColor = Color(0xFFFAE8FF),
                    iconColor = Color(0xFFD946EF)
                )
            }
            category.contains("Rent", ignoreCase = true) || category.contains("Rumah", ignoreCase = true) -> {
                CategoryMeta(
                    icon = Icons.Default.Home,
                    bgColor = Color(0xFFFFEDD5),
                    iconColor = Color(0xFFEA580C)
                )
            }
            else -> {
                CategoryMeta(
                    icon = Icons.Default.Category,
                    bgColor = Color(0xFFF1F5F9),
                    iconColor = Color(0xFF64748B)
                )
            }
        }
    }
}
