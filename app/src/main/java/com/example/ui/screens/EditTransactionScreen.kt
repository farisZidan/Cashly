package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.DateUtils
import com.example.ui.ActiveScreen
import com.example.ui.FinanceViewModel
import com.example.ui.components.GridSelectorField
import com.example.ui.components.GridSelectorItem
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val editingTransaction by viewModel.editingTransaction.collectAsState()
    val txType by viewModel.addTxType.collectAsState()
    val txDate by viewModel.addTxDate.collectAsState()
    val sourceAccountId by viewModel.addTxSourceAccountId.collectAsState()
    val destAccountId by viewModel.addTxDestAccountId.collectAsState()
    val categoryId by viewModel.addTxCategoryId.collectAsState()
    val amount by viewModel.addTxAmount.collectAsState()
    val notes by viewModel.addTxNotes.collectAsState()

    val accounts by viewModel.accounts.collectAsState()
    val categories by viewModel.categories.collectAsState()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val selectedSource = accounts.firstOrNull { it.id == sourceAccountId }
    val selectedDest = accounts.firstOrNull { it.id == destAccountId }
    val selectedCategory = categories.firstOrNull { it.id == categoryId }
    val filteredCategories = categories.filter { it.type == txType }

    val dateCalendar = Calendar.getInstance().apply { timeInMillis = txDate }
    val datePickerDialog = DatePickerDialog(context, { _, y, m, d ->
        val selected = (dateCalendar.clone() as Calendar).apply { set(y, m, d) }
        viewModel.updateTxDate(selected.timeInMillis)
    }, dateCalendar.get(Calendar.YEAR), dateCalendar.get(Calendar.MONTH), dateCalendar.get(Calendar.DAY_OF_MONTH))

    val timePickerDialog = android.app.TimePickerDialog(context, { _, h, m ->
        val selected = (dateCalendar.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m) }
        viewModel.updateTxDate(selected.timeInMillis)
    }, dateCalendar.get(Calendar.HOUR_OF_DAY), dateCalendar.get(Calendar.MINUTE), true)

    val isFormValid = amount.isNotEmpty() && (amount.toDoubleOrNull() ?: 0.0) > 0.0 && (txType == "TRANSFER" || categoryId != null)

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),

            title = {
                Text(
                    text = "Delete Transaction",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "This transaction will be permanently removed.",
                        fontSize = 15.sp
                    )

                    Text(
                        text = "Account balances will be recalculated automatically.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    Button(
                        onClick = {
                            editingTransaction?.let {
                                viewModel.deleteTransaction(
                                    it.transaction
                                )
                            }

                            showDeleteDialog = false
                            viewModel.navigateTo(
                                ActiveScreen.HOME
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {

                    OutlinedButton(
                        onClick = {
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Edit Transaction", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.clearTxForm(); viewModel.navigateTo(ActiveScreen.HOME) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Type Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp)
            ) {
                listOf("EXPENSE", "INCOME", "TRANSFER").forEach { type ->
                    val isSelected = txType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { viewModel.updateTxType(type) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = type.lowercase().replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Date & Time
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier
                        .weight(1.5f)
                        .clickable {
                            datePickerDialog.show()
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CalendarToday, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        Text(DateUtils.formatDateOnly(txDate), fontSize = 14.sp)
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1.5f)
                        .clickable {
                            timePickerDialog.show()
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AccessTime, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        Text(DateUtils.formatTimeOnly(txDate), fontSize = 14.sp)
                    }
                }
            }

            // Source Account
            if (txType != "INCOME") {
                GridSelectorField(
                    title = "Source",
                    value = selectedSource?.name ?: "Select Asset",
                    selectedId = sourceAccountId,
                    columns = 2,
                    items = accounts
                        .filter { it.id != destAccountId }
                        .map {
                            GridSelectorItem(
                                id = it.id,
                                title = it.name
                            )
                        },
                    onSelect = {
                        viewModel.updateTxSourceAccount(it.id)
                    },
                    onClear = {
                        viewModel.updateTxSourceAccount(null)
                    }
                )
            }

            // Destination Account
            if (txType != "EXPENSE") {
                GridSelectorField(
                    title = "Destination",
                    value = selectedDest?.name ?: "Select Asset",
                    selectedId = destAccountId,
                    columns = 2,
                    items = accounts
                        .filter { it.id != sourceAccountId }
                        .map {
                            GridSelectorItem(
                                id = it.id,
                                title = it.name
                            )
                        },
                    headerAction = {
                        if (txType == "TRANSFER") {
                            IconButton(
                                onClick = {
                                    viewModel.swapTransferAccounts()
                                },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = "Swap",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onSelect = {
                        viewModel.updateTxDestAccount(it.id)
                    },

                    onClear = {
                        viewModel.updateTxDestAccount(null)
                    }
                )
            }

            // Category
            if (txType != "TRANSFER") {
                GridSelectorField(
                    title = "Category",
                    value = selectedCategory?.name ?: "Select Category",
                    emoji = selectedCategory?.icon,
                    selectedId = categoryId,
                    columns = 3,
                    items = filteredCategories.map {
                        GridSelectorItem(
                            id = it.id,
                            title = it.name,
                            emoji = it.icon
                        )
                    },
                    onSelect = {
                        viewModel.updateTxCategory(it.id)
                    },
                )
            }

            // Amount
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Amount", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rp", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                        BasicTextField(
                            value = amount,
                            onValueChange = { viewModel.updateTxAmount(it) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Notes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Notes", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    BasicTextField(
                        value = notes,
                        onValueChange = { viewModel.updateTxNotes(it) },
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(52.dp), // Sesuaikan tinggi dengan kebutuhan
                        decorationBox = { innerTextField ->
                            if (notes.isEmpty()) {
                                Text("Transaction description...", color = Color.Gray)
                            }
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { if (viewModel.saveEditedTransaction()) viewModel.navigateTo(ActiveScreen.HOME) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp), enabled = isFormValid, shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Transaction", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
