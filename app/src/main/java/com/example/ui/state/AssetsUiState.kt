package com.example.ui.state

import com.example.data.model.Account

/**
 * State untuk layar Assets.
 */
data class AssetsUiState(
    val totalAssets: Double = 0.0,
    val groupedAccounts: Map<String, List<Account>> = emptyMap(),
    val accountCount: Int = 0
)
