package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.Account
import com.example.data.model.Category
import com.example.data.model.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Database utama aplikasi Cashly.
 */
@Database(
    entities = [Account::class, Transaction::class, Category::class], 
    version = 2, 
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun financeDao(): FinanceDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cashly_database"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration() // Gunakan migrasi manual di produksi
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Callback untuk inisialisasi data bawaan saat database pertama kali dibuat.
     */
    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.categoryDao())
                }
            }
        }

        suspend fun populateInitialData(categoryDao: CategoryDao) {
            val systemCategories = listOf(
                // EXPENSE
                Category(name = "Food", icon = "🍔", type = "EXPENSE", isSystem = true),
                Category(name = "Transport", icon = "🚗", type = "EXPENSE", isSystem = true),
                Category(name = "Shopping", icon = "🛒", type = "EXPENSE", isSystem = true),
                Category(name = "Bills", icon = "🏠", type = "EXPENSE", isSystem = true),
                Category(name = "Health", icon = "🏥", type = "EXPENSE", isSystem = true),
                
                // INCOME
                Category(name = "Salary", icon = "💰", type = "INCOME", isSystem = true),
                Category(name = "Bonus", icon = "🎁", type = "INCOME", isSystem = true),
                Category(name = "Investment", icon = "📈", type = "INCOME", isSystem = true),
                
                // SYSTEM
                Category(name = "Asset Adjustment", icon = "⚙️", type = "SYSTEM", isSystem = true),
                Category(name = "Transfer", icon = "🔁", type = "SYSTEM", isSystem = true)
            )
            categoryDao.insertCategories(systemCategories)
        }
    }
}
