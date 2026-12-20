package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Transaksi.
 * Menyimpan data pengeluaran, pemasukan, atau transfer antar akun.
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val sourceAccountId: Int? = null,
    val destinationAccountId: Int? = null,
    val categoryId: Int? = null,
    val amount: Double,
    val notes: String,
    val type: String, // INCOME, EXPENSE, TRANSFER
    val date: Long
)