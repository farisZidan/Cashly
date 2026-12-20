package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.utils.DateUtils
import com.example.data.db.AppDatabase
import com.example.data.model.Account
import com.example.data.model.Category
import com.example.data.model.Transaction
import com.example.data.model.TransactionWithCategory
import com.example.data.repository.FinanceRepository
import com.example.ui.state.AssetsUiState
import com.example.ui.state.HistoryUiState
import com.example.ui.state.HomeUiState
import com.example.ui.state.StatsUiState
import com.example.ui.state.ChartPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class ActiveScreen {
    HOME, HISTORY, STATS, ASSETS, ADD_TRANSACTION, EDIT_TRANSACTION, SETTINGS, EDIT_ASSET, CATEGORY_MANAGEMENT
}

enum class PeriodFilter {
    WEEKLY, MONTHLY, YEARLY, ALL_TIME
}

data class CategorySummary(
    val category: String,
    val icon: String,
    val amount: Double,
    val percentage: Float,
    val transactionCount: Int
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = FinanceRepository(database.financeDao(), database.categoryDao())

    // --- APP STATE ---

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    private val _currentScreen = MutableStateFlow(ActiveScreen.HOME)
    val currentScreen: StateFlow<ActiveScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: ActiveScreen) {
        _currentScreen.value = screen
    }

    // --- DATA FLOWS ---

    val accounts: StateFlow<List<Account>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionWithCategory>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance())
    val selectedMonth: StateFlow<Calendar> = _selectedMonth.asStateFlow()

    private val _periodFilter = MutableStateFlow(PeriodFilter.MONTHLY)
    val periodFilter: StateFlow<PeriodFilter> = _periodFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statsType = MutableStateFlow("EXPENSE")
    val statsType: StateFlow<String> = _statsType.asStateFlow()

    fun updatePeriodFilter(filter: PeriodFilter) { _periodFilter.value = filter }
    fun updateSelectedMonth(calendar: Calendar) { _selectedMonth.value = calendar }
    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun updateStatsType(type: String) { _statsType.value = type }

    // --- CALCULATIONS & STATS ---

    private fun matchesPeriod(txDate: Long, selected: Calendar, period: PeriodFilter): Boolean {
        val txCal = Calendar.getInstance().apply { timeInMillis = txDate }
        return when (period) {
            PeriodFilter.WEEKLY -> txCal.get(Calendar.WEEK_OF_YEAR) == selected.get(Calendar.WEEK_OF_YEAR) &&
                                   txCal.get(Calendar.YEAR) == selected.get(Calendar.YEAR)
            PeriodFilter.MONTHLY -> txCal.get(Calendar.MONTH) == selected.get(Calendar.MONTH) &&
                                    txCal.get(Calendar.YEAR) == selected.get(Calendar.YEAR)
            PeriodFilter.YEARLY -> txCal.get(Calendar.YEAR) == selected.get(Calendar.YEAR)
            PeriodFilter.ALL_TIME -> true
        }
    }

    val statsCategoryBreakdown: StateFlow<List<CategorySummary>> = combine(
        transactions, _selectedMonth, _periodFilter, _statsType
    ) { txList, month, period, type ->
        val periodTxs = txList.filter { 
            matchesPeriod(it.transaction.date, month, period) && it.transaction.type == type 
        }
        val totalAmount = periodTxs.sumOf { it.transaction.amount }
        if (totalAmount == 0.0) return@combine emptyList()

        periodTxs.groupBy { it.category?.id ?: -1 }
            .map { (_, list) ->
                val first = list.first()
                val sum = list.sumOf { it.transaction.amount }
                CategorySummary(
                    category = first.category?.name ?: "Unknown",
                    icon = first.category?.icon ?: "❓",
                    amount = sum,
                    percentage = (sum / totalAmount).toFloat(),
                    transactionCount = list.size
                )
            }.sortedByDescending { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chartData: StateFlow<List<ChartPoint>> = combine(
        transactions, _selectedMonth, _periodFilter, _statsType
    ) { txList, month, period, type ->
        val filtered = txList.filter { 
            matchesPeriod(it.transaction.date, month, period) && it.transaction.type == type 
        }
        
        when(period) {
            PeriodFilter.WEEKLY -> {
                val start = (month.clone() as Calendar).apply { set(Calendar.DAY_OF_WEEK, firstDayOfWeek) }
                (0..6).map { offset ->
                    val dayCal = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
                    val total = filtered.filter { DateUtils.isSameDay(Calendar.getInstance().apply { timeInMillis = it.transaction.date }, dayCal) }
                                       .sumOf { it.transaction.amount }
                    ChartPoint(label = dayCal.get(Calendar.DAY_OF_MONTH).toString(), amount = total)
                }
            }
            PeriodFilter.MONTHLY -> {
                val daysInMonth = month.getActualMaximum(Calendar.DAY_OF_MONTH)
                (1..daysInMonth).map { day ->
                    val total = filtered.filter { Calendar.getInstance().apply { timeInMillis = it.transaction.date }.get(Calendar.DAY_OF_MONTH) == day }
                                       .sumOf { it.transaction.amount }
                    ChartPoint(label = day.toString(), amount = total)
                }
            }
            PeriodFilter.YEARLY -> {
                (0..11).map { mIdx ->
                    val total = filtered.filter { Calendar.getInstance().apply { timeInMillis = it.transaction.date }.get(Calendar.MONTH) == mIdx }
                                       .sumOf { it.transaction.amount }
                    ChartPoint(label = DateUtils.getMonthShortName(mIdx), amount = total)
                }
            }
            PeriodFilter.ALL_TIME -> {
                filtered.groupBy { 
                    val cal = Calendar.getInstance().apply { timeInMillis = it.transaction.date }
                    DateUtils.formatMonthShort(cal.get(Calendar.MONTH), cal.get(Calendar.YEAR))
                }.map { (key, txs) -> ChartPoint(label = key, amount = txs.sumOf { it.transaction.amount }) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenseTrend: StateFlow<Pair<Double, Double>> = combine(
        transactions, _selectedMonth, _periodFilter, _statsType
    ) { txList, month, period, type ->
        val currentTotal = txList.filter { matchesPeriod(it.transaction.date, month, period) && it.transaction.type == type }
                                .sumOf { it.transaction.amount }
        val prevCal = (month.clone() as Calendar).apply {
            when(period) {
                PeriodFilter.WEEKLY -> add(Calendar.WEEK_OF_YEAR, -1)
                PeriodFilter.MONTHLY -> add(Calendar.MONTH, -1)
                PeriodFilter.YEARLY -> add(Calendar.YEAR, -1)
                else -> {}
            }
        }
        val prevTotal = txList.filter { matchesPeriod(it.transaction.date, prevCal, period) && it.transaction.type == type }
                             .sumOf { it.transaction.amount }
        
        val diff = currentTotal - prevTotal
        val percentage = if (prevTotal == 0.0) (if (currentTotal == 0.0) 0.0 else 100.0) else (diff / prevTotal) * 100
        currentTotal to percentage
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0 to 0.0)

    val balanceTrend: StateFlow<Double> = combine(transactions, _selectedMonth) { txList, month ->
        val thisMonthNet = txList.filter { matchesPeriod(it.transaction.date, month, PeriodFilter.MONTHLY) }
                                .sumOf { if (it.transaction.type == "INCOME") it.transaction.amount else -it.transaction.amount }
        val lastMonthCal = (month.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val lastMonthNet = txList.filter { matchesPeriod(it.transaction.date, lastMonthCal, PeriodFilter.MONTHLY) }
                                .sumOf { if (it.transaction.type == "INCOME") it.transaction.amount else -it.transaction.amount }
        
        if (lastMonthNet == 0.0) 0.0 else ((thisMonthNet - lastMonthNet) / Math.abs(lastMonthNet)) * 100
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // --- UI STATES ---

    val homeUiState: StateFlow<HomeUiState> = combine(accounts, transactions, balanceTrend) { accList, txList, trend ->
        HomeUiState(
            totalBalance = accList.sumOf { it.balance },
            incomeSum = txList.filter { it.transaction.type == "INCOME" }.sumOf { it.transaction.amount },
            expenseSum = txList.filter { it.transaction.type == "EXPENSE" }.sumOf { it.transaction.amount },
            financialTrend = trend,
            recentTransactions = txList.take(4)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    val assetsUiState: StateFlow<AssetsUiState> = combine(accounts, accounts) { accList, _ ->
        AssetsUiState(
            totalAssets = accList.sumOf { it.balance },
            groupedAccounts = accList.groupBy { it.type },
            accountCount = accList.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AssetsUiState())

    val historyUiState: StateFlow<HistoryUiState> = combine(
        transactions, _selectedMonth, _periodFilter, _searchQuery
    ) { txList, month, period, query ->
        val filtered = txList.filter { 
            matchesPeriod(it.transaction.date, month, period) && 
            (query.isBlank() || (it.category?.name?.contains(query, true) ?: false) || it.transaction.notes.contains(query, true))
        }.sortedByDescending { it.transaction.date }

        val dailySums = mutableMapOf<String, Double>()
        val grouped = filtered.groupBy { it ->
            val dateStr = DateUtils.formatHeaderDate(it.transaction.date)
            val amount = if (it.transaction.type == "INCOME") it.transaction.amount else -it.transaction.amount
            dailySums[dateStr] = dailySums.getOrDefault(dateStr, 0.0) + amount
            dateStr
        }

        HistoryUiState(query, grouped, dailySums, filtered.isEmpty())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistoryUiState())

    val statsUiState: StateFlow<StatsUiState> = combine(
        _periodFilter, _statsType, statsCategoryBreakdown, chartData, expenseTrend
    ) { period, type, breakdown, chart, trend ->
        StatsUiState(
            statsType = type,
            categoryBreakdown = breakdown,
            chartData = chart,
            monthlyTrendAmount = trend.first,
            trendPercentage = trend.second,
            trendTitle = if (type == "EXPENSE") "Expense Trend" else "Income Trend",
            trendComparisonText = when(period) {
                PeriodFilter.WEEKLY -> "from last week"
                PeriodFilter.MONTHLY -> "from last month"
                PeriodFilter.YEARLY -> "from last year"
                else -> ""
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    // --- FORM STATES (ADD/EDIT) ---

    private val _addTxType = MutableStateFlow("EXPENSE")
    val addTxType: StateFlow<String> = _addTxType.asStateFlow()

    private val _addTxDate = MutableStateFlow(System.currentTimeMillis())
    val addTxDate: StateFlow<Long> = _addTxDate.asStateFlow()

    private val _addTxSourceAccountId = MutableStateFlow<Int?>(null)
    val addTxSourceAccountId: StateFlow<Int?> = _addTxSourceAccountId.asStateFlow()

    private val _addTxDestAccountId = MutableStateFlow<Int?>(null)
    val addTxDestAccountId: StateFlow<Int?> = _addTxDestAccountId.asStateFlow()

    private val _addTxCategoryId = MutableStateFlow<Int?>(null)
    val addTxCategoryId: StateFlow<Int?> = _addTxCategoryId.asStateFlow()

    private val _addTxAmount = MutableStateFlow("")
    val addTxAmount: StateFlow<String> = _addTxAmount.asStateFlow()

    private val _addTxNotes = MutableStateFlow("")
    val addTxNotes: StateFlow<String> = _addTxNotes.asStateFlow()

    private val _editingTransaction = MutableStateFlow<TransactionWithCategory?>(null)
    val editingTransaction: StateFlow<TransactionWithCategory?> = _editingTransaction.asStateFlow()

    fun updateTxType(type: String) {
        _addTxType.value = type
        _addTxCategoryId.value = null // Reset category selection
    }

    fun updateTxDate(date: Long) { _addTxDate.value = date }
    fun updateTxSourceAccount(id: Int?) { _addTxSourceAccountId.value = id }
    fun updateTxDestAccount(id: Int?) { _addTxDestAccountId.value = id }
    fun updateTxCategory(id: Int?) { _addTxCategoryId.value = id }
    fun updateTxNotes(notes: String) { _addTxNotes.value = notes }
    fun updateTxAmount(amount: String) {
        if (amount.isEmpty() || amount.matches(Regex("^\\d*$"))) _addTxAmount.value = amount
    }

    fun clearTxForm() {
        _editingTransaction.value = null
        _addTxType.value = "EXPENSE"
        _addTxDate.value = System.currentTimeMillis()
        _addTxSourceAccountId.value = accounts.value.firstOrNull()?.id
        _addTxDestAccountId.value = accounts.value.getOrNull(1)?.id
        _addTxCategoryId.value = null
        _addTxAmount.value = ""
        _addTxNotes.value = ""
    }

    fun selectTransactionForEdit(txWithCat: TransactionWithCategory) {
        _editingTransaction.value = txWithCat
        val tx = txWithCat.transaction
        _addTxType.value = tx.type
        _addTxDate.value = tx.date
        _addTxSourceAccountId.value = tx.sourceAccountId
        _addTxDestAccountId.value = tx.destinationAccountId
        _addTxCategoryId.value = tx.categoryId
        _addTxAmount.value = tx.amount.toLong().toString()
        _addTxNotes.value = tx.notes
        navigateTo(ActiveScreen.EDIT_TRANSACTION)
    }

    fun saveTransaction(): Boolean {
        val amountVal = _addTxAmount.value.toDoubleOrNull() ?: 0.0
        if (amountVal <= 0) return false
        if (
            _addTxType.value == "TRANSFER" &&
            _addTxSourceAccountId.value ==
            _addTxDestAccountId.value
        ) {
            return false
        }
        viewModelScope.launch {
            val categoryId =
                if (_addTxType.value == "TRANSFER") {
                    repository
                        .getOrCreateTransferCategory()
                        .id
                } else {
                    _addTxCategoryId.value
                }
            val newTx = Transaction(
                type = _addTxType.value,
                date = _addTxDate.value,
                amount = amountVal,
                sourceAccountId =
                    if (_addTxType.value != "INCOME")
                        _addTxSourceAccountId.value
                    else
                        null,
                destinationAccountId =
                    if (_addTxType.value != "EXPENSE")
                        _addTxDestAccountId.value
                    else
                        null,
                categoryId = categoryId,
                notes = _addTxNotes.value
            )
            repository.insertTransaction(newTx)
            clearTxForm()
        }
        return true
    }

    fun saveEditedTransaction(): Boolean {
        val oldTx =
            _editingTransaction.value?.transaction
                ?: return false
        val amountVal =
            _addTxAmount.value.toDoubleOrNull()
                ?: 0.0
        if (amountVal <= 0) return false
        if (
            _addTxType.value == "TRANSFER" &&
            _addTxSourceAccountId.value ==
            _addTxDestAccountId.value
        ) {
            return false
        }
        viewModelScope.launch {
            val categoryId =
                if (_addTxType.value == "TRANSFER") {
                    repository
                        .getOrCreateTransferCategory()
                        .id
                } else {
                    _addTxCategoryId.value
                }
            val updatedTx = Transaction(
                id = oldTx.id,
                type = _addTxType.value,
                date = _addTxDate.value,
                amount = amountVal,
                sourceAccountId =
                    if (_addTxType.value != "INCOME")
                        _addTxSourceAccountId.value
                    else
                        null,
                destinationAccountId =
                    if (_addTxType.value != "EXPENSE")
                        _addTxDestAccountId.value
                    else
                        null,
                categoryId = categoryId,
                notes = _addTxNotes.value
            )
            repository.updateTransaction(
                oldTx,
                updatedTx
            )
            clearTxForm()
        }
        return true
    }

    fun deleteTransaction(tx: Transaction) {
        viewModelScope.launch { repository.deleteTransaction(tx) }
    }

    fun swapTransferAccounts() {
        val source = _addTxSourceAccountId.value
        val dest = _addTxDestAccountId.value

        _addTxSourceAccountId.value = dest
        _addTxDestAccountId.value = source
    }

    // --- ASSETS MANAGEMENT ---

    private val _accountName = MutableStateFlow("")
    val accountName: StateFlow<String> = _accountName.asStateFlow()

    private val _accountType = MutableStateFlow("Bank")
    val accountType: StateFlow<String> = _accountType.asStateFlow()

    private val _accountBalance = MutableStateFlow("")
    val accountBalance: StateFlow<String> = _accountBalance.asStateFlow()

    fun updateAccountName(name: String) { _accountName.value = name }
    fun updateAccountType(type: String) { _accountType.value = type }
    fun updateAccountBalance(balance: String) {
        if (balance.isEmpty() || balance.matches(Regex("^\\d*$"))) _accountBalance.value = balance
    }

    fun saveAccount() {
        if (_accountName.value.isBlank()) return
        val bal = _accountBalance.value.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repository.insertAccount(Account(name = _accountName.value, type = _accountType.value, balance = bal))
            _accountName.value = ""
            _accountBalance.value = ""
        }
    }

    private val _editingAccount = MutableStateFlow<Account?>(null)
    val editingAccount: StateFlow<Account?> = _editingAccount.asStateFlow()

    private val _editAccountBalance = MutableStateFlow("")
    val editAccountBalance: StateFlow<String> = _editAccountBalance.asStateFlow()

    private val _adjustReason = MutableStateFlow("")
    val adjustReason: StateFlow<String> = _adjustReason.asStateFlow()

    fun selectAccountForEdit(account: Account) {
        _editingAccount.value = account
        _editAccountBalance.value = account.balance.toLong().toString()
        _adjustReason.value = ""
        navigateTo(ActiveScreen.EDIT_ASSET)
    }

    fun updateEditAccountBalance(balance: String) {
        if (balance.isEmpty() || balance.matches(Regex("^\\d*$"))) _editAccountBalance.value = balance
    }

    fun updateAdjustReason(reason: String) { _adjustReason.value = reason }

    fun saveAccountBalance(): Boolean {
        val account = _editingAccount.value ?: return false
        val newBalance = _editAccountBalance.value.toDoubleOrNull() ?: return false
        val diff = newBalance - account.balance
        if (diff == 0.0) return true

        viewModelScope.launch {
            val adjCategory = repository.getOrCreateAssetAdjustmentCategory()
            val adjTx = Transaction(
                type = if (diff > 0) "INCOME" else "EXPENSE",
                date = System.currentTimeMillis(),
                amount = Math.abs(diff),
                sourceAccountId = if (diff < 0) account.id else null,
                destinationAccountId = if (diff > 0) account.id else null,
                categoryId = adjCategory.id,
                notes = "Asset adjustment: ${_adjustReason.value}"
            )
            repository.insertTransaction(adjTx)
            // Balance updated by DAO transaction trigger
            navigateTo(ActiveScreen.ASSETS)
        }
        return true
    }
    
    fun deleteAccount(account: Account) {
        viewModelScope.launch { repository.deleteAccount(account) }
    }

    // --- CATEGORY MANAGEMENT ---

    private val _categoryName = MutableStateFlow("")
    val categoryName: StateFlow<String> = _categoryName.asStateFlow()

    private val _categoryIcon = MutableStateFlow("🍔")
    val categoryIcon: StateFlow<String> = _categoryIcon.asStateFlow()

    private val _categoryType = MutableStateFlow("EXPENSE")
    val categoryType: StateFlow<String> = _categoryType.asStateFlow()

    fun updateCategoryName(name: String) { _categoryName.value = name }
    fun updateCategoryIcon(icon: String) { _categoryIcon.value = icon }
    fun updateCategoryType(type: String) { _categoryType.value = type }

    fun saveCategory() {
        if (_categoryName.value.isBlank()) return
        viewModelScope.launch {
            val cat = Category(
                name = _categoryName.value,
                icon = _categoryIcon.value,
                type = _categoryType.value,
                isSystem = false
            )
            repository.insertCategory(cat)
            _categoryName.value = ""
        }
    }

    fun deleteCategory(category: Category) {
        if (category.isSystem) return
        viewModelScope.launch { repository.deleteCategory(category) }
    }

    // --- DIALOG STATES ---

    private val _showAddAssetDialog = MutableStateFlow(false)
    val showAddAssetDialog: StateFlow<Boolean> = _showAddAssetDialog.asStateFlow()

    private val _showDeleteAssetDialog = MutableStateFlow(false)
    val showDeleteAssetDialog: StateFlow<Boolean> = _showDeleteAssetDialog.asStateFlow()

    fun setShowAddAssetDialog(show: Boolean) { _showAddAssetDialog.value = show }
    fun setShowDeleteAssetDialog(show: Boolean) { _showDeleteAssetDialog.value = show }

    fun resetData() {
        viewModelScope.launch { repository.resetDatabase() }
    }
}
