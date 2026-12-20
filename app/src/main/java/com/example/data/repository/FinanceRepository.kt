package com.example.data.repository

import com.example.data.db.CategoryDao
import com.example.data.db.FinanceDao
import com.example.data.model.Account
import com.example.data.model.Category
import com.example.data.model.Transaction
import com.example.data.model.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

/**
 * Repository pusat untuk mengelola data Keuangan, Akun, dan Kategori.
 */
class FinanceRepository(
    private val financeDao: FinanceDao,
    private val categoryDao: CategoryDao
) {
    // --- ACCOUNTS ---
    val allAccounts: Flow<List<Account>> = financeDao.getAllAccounts()

    suspend fun insertAccount(account: Account) = financeDao.insertAccount(account)
    suspend fun deleteAccount(account: Account) = financeDao.deleteAccount(account)

    // --- TRANSACTIONS ---
    // Sekarang mengembalikan Transaksi beserta datanya Kategorinya
    val allTransactions: Flow<List<TransactionWithCategory>> = financeDao.getAllTransactions()

    suspend fun insertTransaction(transaction: Transaction) {
        financeDao.insertTransactionAndUpdateBalances(transaction)
    }

    suspend fun updateTransaction(oldTransaction: Transaction, newTransaction: Transaction) {
        financeDao.updateTransactionAndUpdateBalances(oldTransaction, newTransaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        financeDao.deleteTransactionAndRollbackBalances(transaction)
    }

    suspend fun getOrCreateTransferCategory(): Category {
        val existing = categoryDao.getCategoryByNameAndType("Transfer", "SYSTEM")
        if (existing != null) return existing

        val newCategory = Category(
            name = "Transfer",
            icon = "🔁",
            type = "SYSTEM",
            isSystem = true
        )
        val id = categoryDao.insertCategory(newCategory)
        return newCategory.copy(id = id.toInt())
    }


    // --- CATEGORIES ---
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    
    fun getCategoriesByType(type: String): Flow<List<Category>> = 
        categoryDao.getCategoriesByType(type)

    suspend fun insertCategory(category: Category) = categoryDao.insertCategory(category)
    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)
    
    suspend fun getOrCreateAssetAdjustmentCategory(): Category {
        val existing = categoryDao.getCategoryByNameAndType("Asset Adjustment", "SYSTEM")
        if (existing != null) return existing
        
        val newCategory = Category(
            name = "Asset Adjustment",
            icon = "⚙️",
            type = "SYSTEM",
            isSystem = true
        )
        val id = categoryDao.insertCategory(newCategory)
        return newCategory.copy(id = id.toInt())
    }

    // --- SYSTEM ---
    suspend fun resetDatabase() {
        financeDao.deleteAllTransactions()
    }
}
