package com.example.data.db

import androidx.room.*
import com.example.data.model.Account
import com.example.data.model.Transaction
import com.example.data.model.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    // --- ACCOUNTS ---

    @Query("SELECT * FROM accounts")
    fun getAllAccounts(): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: Int): Account?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<Account>)

    @Update
    suspend fun updateAccount(account: Account)

    @Delete
    suspend fun deleteAccount(account: Account)

    // --- TRANSACTIONS ---

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionWithCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    /**
     * Menyimpan transaksi dan memperbarui saldo akun secara atomik.
     */
    @androidx.room.Transaction
    suspend fun insertTransactionAndUpdateBalances(transaction: Transaction) {
        insertTransaction(transaction)
        applyTransactionEffect(transaction)
    }

    /**
     * Menghapus transaksi dan mengembalikan saldo akun secara atomik.
     */
    @androidx.room.Transaction
    suspend fun deleteTransactionAndRollbackBalances(transaction: Transaction) {
        deleteTransaction(transaction)
        rollbackTransactionEffect(transaction)
    }

    /**
     * Memperbarui transaksi dengan membatalkan efek lama dan menerapkan efek baru.
     */
    @androidx.room.Transaction
    suspend fun updateTransactionAndUpdateBalances(oldTx: Transaction, newTx: Transaction) {
        rollbackTransactionEffect(oldTx)
        updateTransactionOnly(newTx)
        applyTransactionEffect(newTx)
    }

    @Update(entity = Transaction::class)
    suspend fun updateTransactionOnly(transaction: Transaction)

    // --- HELPER METHODS FOR BALANCE CONSISTENCY ---

    @androidx.room.Transaction
    suspend fun applyTransactionEffect(tx: Transaction) {
        when (tx.type) {
            "EXPENSE" -> {
                tx.sourceAccountId?.let { id ->
                    val acc = getAccountById(id)
                    if (acc != null) updateAccount(acc.copy(balance = acc.balance - tx.amount))
                }
            }
            "INCOME" -> {
                tx.destinationAccountId?.let { id ->
                    val acc = getAccountById(id)
                    if (acc != null) updateAccount(acc.copy(balance = acc.balance + tx.amount))
                }
            }
            "TRANSFER" -> {
                tx.sourceAccountId?.let { sId ->
                    val sAcc = getAccountById(sId)
                    if (sAcc != null) updateAccount(sAcc.copy(balance = sAcc.balance - tx.amount))
                }
                tx.destinationAccountId?.let { dId ->
                    val dAcc = getAccountById(dId)
                    if (dAcc != null) updateAccount(dAcc.copy(balance = dAcc.balance + tx.amount))
                }
            }
        }
    }

    @androidx.room.Transaction
    suspend fun rollbackTransactionEffect(tx: Transaction) {
        when (tx.type) {
            "EXPENSE" -> {
                tx.sourceAccountId?.let { id ->
                    val acc = getAccountById(id)
                    if (acc != null) updateAccount(acc.copy(balance = acc.balance + tx.amount))
                }
            }
            "INCOME" -> {
                tx.destinationAccountId?.let { id ->
                    val acc = getAccountById(id)
                    if (acc != null) updateAccount(acc.copy(balance = acc.balance - tx.amount))
                }
            }
            "TRANSFER" -> {
                tx.sourceAccountId?.let { sId ->
                    val sAcc = getAccountById(sId)
                    if (sAcc != null) updateAccount(sAcc.copy(balance = sAcc.balance + tx.amount))
                }
                tx.destinationAccountId?.let { dId ->
                    val dAcc = getAccountById(dId)
                    if (dAcc != null) updateAccount(dAcc.copy(balance = dAcc.balance - tx.amount))
                }
            }
        }
    }
}
