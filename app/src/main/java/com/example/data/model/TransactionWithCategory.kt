package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * POJO untuk menggabungkan Transaksi dengan data Kategorinya.
 */
data class TransactionWithCategory(

    @Embedded
    val transaction: Transaction,

    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: Category?,

    @Relation(
        parentColumn = "sourceAccountId",
        entityColumn = "id"
    )
    val sourceAccount: Account?,

    @Relation(
        parentColumn = "destinationAccountId",
        entityColumn = "id"
    )
    val destinationAccount: Account?
)
