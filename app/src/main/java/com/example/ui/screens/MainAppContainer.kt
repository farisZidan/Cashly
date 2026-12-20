package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.DateUtils
import com.example.ui.ActiveScreen
import com.example.ui.PeriodFilter
import com.example.ui.FinanceViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val periodFilter by viewModel.periodFilter.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current

    val onShowDatePicker = {
        val dpd = android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val newCal = (selectedMonth.clone() as Calendar).apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                viewModel.updateSelectedMonth(newCal)
            },
            selectedMonth.get(Calendar.YEAR),
            selectedMonth.get(Calendar.MONTH),
            selectedMonth.get(Calendar.DAY_OF_MONTH)
        )
        dpd.show()
    }

    // List of screens that should use the GLOBAL Scaffold (TopBar, BottomBar, FAB)
    val mainScreens = listOf(ActiveScreen.HOME, ActiveScreen.HISTORY, ActiveScreen.ASSETS, ActiveScreen.STATS)

    if (currentScreen in mainScreens) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                when (currentScreen) {
                    ActiveScreen.HOME -> {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Cashly",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("app_logo")
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.navigateTo(ActiveScreen.SETTINGS) },
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                        )
                    }
                    ActiveScreen.HISTORY, ActiveScreen.STATS -> {
                        var expanded by remember { mutableStateOf(false) }
                        val periodLabel = when (periodFilter) {
                            PeriodFilter.WEEKLY ->
                                DateUtils.formatWeekRange(selectedMonth)

                            PeriodFilter.MONTHLY ->
                                DateUtils.formatMonthYear(selectedMonth.timeInMillis)

                            PeriodFilter.YEARLY ->
                                selectedMonth.get(Calendar.YEAR).toString()

                            PeriodFilter.ALL_TIME ->
                                "All Time"
                        }
                        TopAppBar(
                            title = {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            enabled = periodFilter != PeriodFilter.ALL_TIME,
                                            onClick = {
                                                val newCal = (selectedMonth.clone() as Calendar).apply {
                                                    when (periodFilter) {
                                                        PeriodFilter.WEEKLY ->
                                                            add(Calendar.WEEK_OF_YEAR, -1)

                                                        PeriodFilter.MONTHLY ->
                                                            add(Calendar.MONTH, -1)

                                                        PeriodFilter.YEARLY ->
                                                            add(Calendar.YEAR, -1)

                                                        PeriodFilter.ALL_TIME -> {}
                                                    }
                                                }
                                                viewModel.updateSelectedMonth(newCal)
                                        }
                                        ) {
                                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                                        }
                                        Text(
                                            text =periodLabel,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.clickable(
                                                enabled = periodFilter != PeriodFilter.ALL_TIME
                                            ) {
                                                onShowDatePicker()
                                            }
                                        )
                                        IconButton(
                                            enabled = periodFilter != PeriodFilter.ALL_TIME,
                                            onClick = {
                                                val newCal = (selectedMonth.clone() as Calendar).apply {
                                                    when (periodFilter) {
                                                        PeriodFilter.WEEKLY ->
                                                            add(Calendar.WEEK_OF_YEAR, 1)

                                                        PeriodFilter.MONTHLY ->
                                                            add(Calendar.MONTH, 1)

                                                        PeriodFilter.YEARLY ->
                                                            add(Calendar.YEAR, 1)

                                                        PeriodFilter.ALL_TIME -> {}
                                                    }
                                                }
                                                viewModel.updateSelectedMonth(newCal)
                                        }
                                        ) {
                                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Month")
                                        }
                                    }

                                    Box {

                                        Card(
                                            onClick = { expanded = true },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            border = CardDefaults.outlinedCardBorder()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 6.dp
                                                ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {

                                                Text(
                                                    text = when (periodFilter) {
                                                        PeriodFilter.WEEKLY -> "Week"
                                                        PeriodFilter.MONTHLY -> "Month"
                                                        PeriodFilter.YEARLY -> "Year"
                                                        PeriodFilter.ALL_TIME -> "All Time"
                                                    },
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                Icon(
                                                    imageVector = Icons.Default.ArrowDropDown,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = {
                                                expanded = false
                                            },
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(
                                                    text = "Weekly",
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ) },
                                                onClick = {
                                                    viewModel.updatePeriodFilter(
                                                        PeriodFilter.WEEKLY
                                                    )
                                                    expanded = false
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = { Text(
                                                    text = "Monthly",
                                                    color = MaterialTheme.colorScheme.onSurface) },
                                                onClick = {
                                                    viewModel.updatePeriodFilter(
                                                        PeriodFilter.MONTHLY
                                                    )
                                                    expanded = false
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = { Text(
                                                    text = "Yearly",
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ) },
                                                onClick = {
                                                    viewModel.updatePeriodFilter(
                                                        PeriodFilter.YEARLY
                                                    )
                                                    expanded = false
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = { Text(
                                                    text = "All Time",
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ) },
                                                onClick = {
                                                    viewModel.updatePeriodFilter(
                                                        PeriodFilter.ALL_TIME
                                                    )
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { viewModel.navigateTo(ActiveScreen.HOME) }) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                        )
                    }
                    ActiveScreen.ASSETS -> {
                        var expanded by remember { mutableStateOf(false) }
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Assets",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("assets_header")
                                )
                            },
                            actions = {
                                Box {
                                    IconButton(
                                        onClick = {
                                            expanded = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "Options",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = {
                                            expanded = false
                                        },
                                        containerColor =
                                            MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(16.dp),
                                        shadowElevation = 8.dp,
                                        tonalElevation = 0.dp
                                    ) {

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "Add Asset",
                                                    fontWeight = FontWeight.Medium
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            colors = MenuDefaults.itemColors(
                                                textColor =
                                                    MaterialTheme.colorScheme.onSurface
                                            ),
                                            onClick = {
                                                viewModel.setShowAddAssetDialog(true)
                                                expanded = false
                                            }
                                        )

                                        HorizontalDivider(
                                            color =
                                                MaterialTheme.colorScheme.outline.copy(
                                                    alpha = 0.15f
                                                )
                                        )

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "Delete Asset",
                                                    fontWeight = FontWeight.Medium,
                                                    color =
                                                        MaterialTheme.colorScheme.error
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = null,
                                                    tint =
                                                        MaterialTheme.colorScheme.error
                                                )
                                            },
                                            colors = MenuDefaults.itemColors(
                                                textColor =
                                                    MaterialTheme.colorScheme.error
                                            ),
                                            onClick = {
                                                viewModel.setShowDeleteAssetDialog(true)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                        )
                    }
                    else -> {}
                }
            },
            bottomBar = {
                val isDarkTheme = isSystemInDarkTheme()
                val activeColor = MaterialTheme.colorScheme.primary
                val borderColor =
                    if (isDarkTheme)
                        Color(0xFF334155)
                    else
                        Color(0xFFE2E8F0)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.drawBehind {
                        drawLine(
                            color = borderColor,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                ) {
                    val tabs = listOf(
                        NavigationTabItem(ActiveScreen.HOME, Icons.Filled.Home, Icons.Outlined.Home, "Home"),
                        NavigationTabItem(ActiveScreen.HISTORY, Icons.Filled.History, Icons.Outlined.History, "History"),
                        NavigationTabItem(ActiveScreen.STATS, Icons.Filled.BarChart, Icons.Outlined.BarChart, "Stats"),
                        NavigationTabItem(ActiveScreen.ASSETS, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "Assets")
                    )

                    tabs.forEach { tab ->
                        val isSelected = currentScreen == tab.screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.navigateTo(tab.screen) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor =
                                    if (isDarkTheme)
                                        Color(0xFF94A3B8)
                                    else
                                        Color(0xFF6B7280),
                                unselectedTextColor =
                                    if (isDarkTheme)
                                        Color(0xFF94A3B8)
                                    else
                                        Color(0xFF6B7280)
                            ),
                            modifier = Modifier.testTag("tab_${tab.label.lowercase()}")
                        )
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.navigateTo(ActiveScreen.ADD_TRANSACTION) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(8.dp)
                        .testTag("global_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Transaction",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    ActiveScreen.HOME -> HomeScreen(viewModel = viewModel)
                    ActiveScreen.HISTORY -> HistoryScreen(viewModel = viewModel)
                    ActiveScreen.STATS -> StatsScreen(viewModel = viewModel)
                    ActiveScreen.ASSETS -> AssetsScreen(viewModel = viewModel)
                    else -> {}
                }
            }
        }
    } else {
        // Special screens (Add, Edit, Settings) use their OWN Scaffold
        Box(modifier = modifier.fillMaxSize()) {
            when (currentScreen) {
                ActiveScreen.ADD_TRANSACTION -> AddTransactionScreen(viewModel = viewModel)
                ActiveScreen.EDIT_TRANSACTION -> EditTransactionScreen(viewModel = viewModel)
                ActiveScreen.SETTINGS -> SettingsScreen(viewModel = viewModel)
                ActiveScreen.EDIT_ASSET -> EditAssetScreen(viewModel = viewModel)
                ActiveScreen.CATEGORY_MANAGEMENT -> CategoryManagementScreen(viewModel = viewModel)
                else -> {}
            }
        }
    }
}

data class NavigationTabItem(
    val screen: ActiveScreen,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val label: String
)