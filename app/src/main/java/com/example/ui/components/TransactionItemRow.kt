package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.CurrencyUtils
import com.example.core.utils.DateUtils
import com.example.data.model.TransactionWithCategory
import com.example.ui.theme.GreenIncome

/**
 * Baris item untuk satu transaksi tunggal.
 */

@Composable
fun TransactionItemRow(
    txWithCat: TransactionWithCategory,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val tx = txWithCat.transaction
    val category = txWithCat.category

    val amountColor =
        when (tx.type) {
            "INCOME" -> GreenIncome
            "EXPENSE" -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        }

    val amountPrefix =
        when (tx.type) {
            "INCOME" -> "+"
            "EXPENSE" -> "-"
            else -> ""
        }

    val accountText =
        when (tx.type) {
            "TRANSFER" ->
                "${txWithCat.sourceAccount?.name ?: "Unknown"} → ${txWithCat.destinationAccount?.name ?: "Unknown"}"

            "INCOME" ->
                txWithCat.destinationAccount?.name ?: "Unknown"

            else ->
                txWithCat.sourceAccount?.name ?: "Unknown"
        }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("tx_item_${tx.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            if (tx.notes.isBlank())
                                category?.name ?: "Transaction"
                            else
                                tx.notes,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = accountText,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {

                    Text(
                        text =
                            amountPrefix +
                                    CurrencyUtils.formatAmountNoSign(
                                        tx.amount
                                    ),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text =
                            DateUtils.formatDateTime(
                                tx.date
                            ),
                        fontSize = 12.sp,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "${category?.icon ?: "📄"} ${category?.name ?: "Unknown"}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

    }
}