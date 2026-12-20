package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Kategori untuk pengelompokan transaksi.
 */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) 
    val id: Int = 0,
    val name: String,
    val icon: String, // Emoji unicode string (e.g. "🍔")
    val type: String, // INCOME, EXPENSE, SYSTEM
    val isSystem: Boolean = false
)
