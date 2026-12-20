package com.example.ui.state

import com.example.ui.CategorySummary
import com.example.ui.state.ChartPoint

/**
 * State untuk layar Stats.
 */
data class StatsUiState(
    val statsType: String = "EXPENSE",
    val categoryBreakdown: List<CategorySummary> = emptyList(),

    val chartData: List<ChartPoint> = emptyList(),

    val monthlyTrendAmount: Double = 0.0,
    val trendPercentage: Double = 0.0,
    val trendTitle: String = "",
    val trendComparisonText: String = ""
)
