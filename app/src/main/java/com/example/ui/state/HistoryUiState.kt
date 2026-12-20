package com.example.ui.state

import com.example.data.model.TransactionWithCategory

/**
 * State untuk layar History.
 */
data class HistoryUiState(
    val searchQuery: String = "",
    val groupedTransactions: Map<String, List<TransactionWithCategory>> = emptyMap(),
    val dailySums: Map<String, Double> = emptyMap(),
    val isEmpty: Boolean = true
)
