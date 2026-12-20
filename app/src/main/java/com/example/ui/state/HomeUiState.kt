package com.example.ui.state

import com.example.data.model.Account
import com.example.data.model.TransactionWithCategory

/**
 * State untuk layar Home.
 */
data class HomeUiState(
    val totalBalance: Double = 0.0,
    val incomeSum: Double = 0.0,
    val expenseSum: Double = 0.0,
    val financialTrend: Double = 0.0,
    val recentTransactions: List<TransactionWithCategory> = emptyList(),
)
