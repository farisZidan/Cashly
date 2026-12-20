package com.example.ui.screens

/**
 * AssetsScreen.kt
 * 
 * Layar manajemen aset. Menampilkan total aset dan daftar akun yang dikelompokkan.
 */

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.CurrencyUtils
import com.example.data.model.Account
import com.example.ui.FinanceViewModel
import com.example.ui.components.AccountCard
import com.example.ui.components.SummaryCardContainer
import androidx.compose.ui.graphics.Color

@Composable
fun AssetsScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.assetsUiState.collectAsState()
    
    val showAddDialog by viewModel.showAddAssetDialog.collectAsState()
    val showDeleteDialog by viewModel.showDeleteAssetDialog.collectAsState()
    
    val name by viewModel.accountName.collectAsState()
    val balance by viewModel.accountBalance.collectAsState()
    val type by viewModel.accountType.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            
            item {
                TotalAssetsCard(totalBalance = uiState.totalAssets, accountCount = uiState.accountCount)
            }

            uiState.groupedAccounts.forEach { (accType, accountList) ->
                item {
                    AccountGroupSection(
                        title = accType,
                        accounts = accountList,
                        onAccountClick = { viewModel.selectAccountForEdit(it) }
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = {
                    viewModel.setShowAddAssetDialog(false)
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Column {
                        Text(
                            text = "Add New Asset",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )
                        Text(
                            text = "Create a new account to track funds",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                viewModel.updateAccountName(it)
                            },
                            label = {
                                Text("Asset Name")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = balance,
                            onValueChange = {
                                viewModel.updateAccountBalance(it)
                            },
                            label = {
                                Text("Initial Balance")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Text(
                            text = "Asset Type",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "Bank",
                                "E-Wallet",
                                "Cash"
                            ).forEachIndexed { index, item ->
                                SegmentedButton(
                                    selected = type == item,
                                    onClick = {
                                        viewModel.updateAccountType(item)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = 3
                                    ),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = MaterialTheme.colorScheme.primary,
                                        activeContentColor = Color.White,

                                        inactiveContainerColor = Color.Transparent,
                                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,

                                        activeBorderColor = MaterialTheme.colorScheme.primary,
                                        inactiveBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Text(item)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        OutlinedButton(
                            onClick = {
                                viewModel.setShowAddAssetDialog(false)
                            }
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                viewModel.saveAccount()
                                viewModel.setShowAddAssetDialog(false)
                            },
                            enabled = name.isNotBlank()
                        ) {
                            Text("Add Asset")
                        }
                    }
                },
                dismissButton = {}
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    viewModel.setShowDeleteAssetDialog(false)
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                title = {

                    Text(
                        text = "Delete Asset",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Select an asset to delete. This action cannot be undone.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )
                        uiState.groupedAccounts
                            .values
                            .flatten()
                            .forEach { account ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.deleteAccount(
                                                account
                                            )

                                            viewModel
                                                .setShowDeleteAssetDialog(
                                                    false
                                                )
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = CardDefaults.outlinedCardBorder()
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement =
                                            Arrangement.SpaceBetween,
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Column {

                                            Text(
                                                text = account.name,
                                                fontWeight = FontWeight.SemiBold
                                            )

                                            Text(
                                                text = account.type,
                                                fontSize = 12.sp,
                                                color =
                                                    MaterialTheme
                                                        .colorScheme
                                                        .onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector =
                                                Icons.Default.Delete,
                                            contentDescription = null,
                                            tint =
                                                MaterialTheme
                                                    .colorScheme
                                                    .error
                                        )
                                    }
                                }

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )
                            }
                    }
                },
                confirmButton = {},
                dismissButton = {

                    OutlinedButton(
                        onClick = {
                            viewModel.setShowDeleteAssetDialog(false)
                        }
                    ) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

@Composable
private fun TotalAssetsCard(
    totalBalance: Double,
    accountCount: Int
) {
    SummaryCardContainer(
        modifier = Modifier.testTag("total_assets_card")
    ) {
        Text(
            text = "Total Assets",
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
            Icon(
                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )

            Spacer(
                modifier = Modifier.width(4.dp)
            )

            Text(
                text = "Across $accountCount accounts",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AccountGroupSection(
    title: String,
    accounts: List<Account>,
    onAccountClick: (Account) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
        accounts.forEach { account ->
            AccountCard(account = account, onClick = { onAccountClick(account) })
        }
    }
}
