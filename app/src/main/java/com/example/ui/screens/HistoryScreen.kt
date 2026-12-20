package com.example.ui.screens

/**
 * HistoryScreen.kt
 * 
 * Layar riwayat transaksi. Menampilkan daftar transaksi yang dikelompokkan
 * berdasarkan tanggal dan mendukung pencarian.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.CurrencyUtils
import com.example.data.model.TransactionWithCategory
import com.example.ui.FinanceViewModel
import com.example.ui.components.TransactionItemRow
import com.example.ui.theme.GreenIncome
import com.example.ui.theme.RedExpense

@Composable
fun HistoryScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.historyUiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search Bar & Filter Row
        SearchBarRow(
            query = uiState.searchQuery,
            onQueryChange = { viewModel.updateSearchQuery(it) }
        )

        if (uiState.isEmpty) {
            EmptyHistoryView(isSearching = uiState.searchQuery.isNotEmpty())
        } else {
            TransactionsList(
                groupedTransactions = uiState.groupedTransactions,
                dailySums = uiState.dailySums,
                onTransactionClick = { viewModel.selectTransactionForEdit(it) },
                onTransactionDelete = { viewModel.deleteTransaction(it.transaction) }
            )
        }
    }
}

@Composable
private fun SearchBarRow(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search transactions...", fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("search_field"),
            singleLine = true
        )

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { /* Filter Action */ }
                .testTag("filter_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "Filter",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmptyHistoryView(isSearching: Boolean)
{
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No transactions found",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isSearching) "Try searching a different keyword." else "Select another month or add a transaction.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TransactionsList(
    groupedTransactions: Map<String, List<TransactionWithCategory>>,
    dailySums: Map<String, Double>,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    onTransactionDelete: (TransactionWithCategory) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        groupedTransactions.forEach { (dateHeader, txList) ->
            item {
                val sum = dailySums[dateHeader] ?: 0.0
                val sumPrefix = if (sum >= 0) "+" else "-"
                val sumColor = if (sum >= 0) GreenIncome else RedExpense

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "$sumPrefix${CurrencyUtils.formatAmountNoSign(sum)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = sumColor
                    )
                }
            }

            items(txList, key = { it.transaction.id }) { tx ->
                TransactionItemRow(
                    txWithCat = tx,
                    onClick = { onTransactionClick(tx) },
                    onDelete = { onTransactionDelete(tx) }
                )
            }
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}
