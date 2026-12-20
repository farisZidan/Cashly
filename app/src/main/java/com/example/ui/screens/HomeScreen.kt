package com.example.ui.screens

/**
 * HomeScreen.kt
 * 
 * Layar utama aplikasi Cashly. Menampilkan ringkasan keuangan pengguna
 * melalui HomeUiState dari ViewModel.
 */

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.CurrencyUtils
import com.example.ui.ActiveScreen
import com.example.ui.FinanceViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SummaryCardContainer
import com.example.ui.components.TransactionItemRow
import com.example.ui.theme.GreenIncome
import com.example.ui.theme.RedExpense

@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    // Collect UI state dari ViewModel
    val uiState by viewModel.homeUiState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Total Balance Card
        item {
            TotalBalanceCard(
                totalBalance = uiState.totalBalance,
                trend = uiState.financialTrend
            )
        }

        // 2. Income & Expenses Summary
        item {
            IncomeExpenseSummary(
                income = uiState.incomeSum,
                expense = uiState.expenseSum
            )
        }

        // 3. Section Header
        item {
            RecentTransactionsHeader(
                onViewAllClick = { viewModel.navigateTo(ActiveScreen.HISTORY) }
            )
        }

        // 4. Recent Transactions List
        if (uiState.recentTransactions.isEmpty()) {
            item {
                EmptyStateCard()
            }
        } else {
            items(uiState.recentTransactions, key = { it.transaction.id }) { tx ->
                TransactionItemRow(
                    txWithCat = tx,
                    onClick = { viewModel.selectTransactionForEdit(tx) },
                    onDelete = { viewModel.deleteTransaction(tx.transaction) }
                )
            }
        }
        
        // Footer spacer
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun TotalBalanceCard(
    totalBalance: Double,
    trend: Double
) {

    SummaryCardContainer(
        modifier = Modifier.testTag("total_balance_card")
    ) {

        Text(
            text = "Total Balance",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = CurrencyUtils.formatAmount(totalBalance),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            val isPositive = trend >= 0

            val trendIcon =
                if (isPositive)
                    Icons.AutoMirrored.Filled.TrendingUp
                else
                    Icons.AutoMirrored.Filled.TrendingDown

            val trendColor =
                if (isPositive)
                    GreenIncome
                else
                    RedExpense

            Icon(
                imageVector = trendIcon,
                contentDescription = null,
                tint = trendColor,
                modifier = Modifier.size(16.dp)
            )

            Spacer(
                modifier = Modifier.width(4.dp)
            )

            Text(
                text =
                    "${String.format("%.1f", kotlin.math.abs(trend))}% from last month",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = trendColor
            )
        }
    }
}

@Composable
private fun IncomeExpenseSummary(income: Double, expense: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(
            label = "Income",
            amount = income,
            icon = Icons.Default.ArrowDownward,
            iconColor = GreenIncome,
            testTag = "income_summary_card"
        )
        SummaryCard(
            label = "Expenses",
            amount = expense,
            icon = Icons.Default.ArrowUpward,
            iconColor = RedExpense,
            testTag = "expense_summary_card"
        )
    }
}

@Composable
private fun RowScope.SummaryCard(
    label: String,
    amount: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    testTag: String
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder(enabled = true),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = CurrencyUtils.formatAmountCompact(amount.coerceAtLeast(0.0)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (label == "Income") iconColor else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RecentTransactionsHeader(onViewAllClick: () -> Unit)
{
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Recent Transactions",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "View All",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable { onViewAllClick() }
                .padding(4.dp)
                .testTag("view_all_transactions")
        )
    }
}
