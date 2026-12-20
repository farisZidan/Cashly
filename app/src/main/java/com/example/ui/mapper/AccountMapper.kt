package com.example.ui.mapper

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.Account

/**
 * Metadata untuk ikon akun.
 */
data class AccountIconMeta(
    val icon: ImageVector,
    val bgColor: Color,
    val tint: Color
)

/**
 * Mapper untuk mengubah akun menjadi metadata UI (Ikon & Warna).
 */
object AccountMapper {

    @Composable
    fun getAccountIconMeta(account: Account): AccountIconMeta {
        return when {
            account.name.contains("BCA", true) || account.name.contains("Bank", true) -> {
                AccountIconMeta(Icons.Default.AccountBalance, Color(0xFFE3F2FD), Color(0xFF1976D2))
            }
            account.name.contains("Cash", true) || account.name.contains("Tunai", true) -> {
                AccountIconMeta(Icons.Default.Payments, Color(0xFFE8F5E9), Color(0xFF388E3C))
            }
            account.name.contains("Gopay", true) || account.name.contains("OVO", true) || account.name.contains("Wallet", true) -> {
                AccountIconMeta(Icons.Default.AccountBalanceWallet, Color(0xFFF3E5F5), Color(0xFF7B1FA2))
            }
            else -> {
                AccountIconMeta(Icons.Default.CreditCard, Color(0xFFF5F5F5), Color(0xFF616161))
            }
        }
    }
}
