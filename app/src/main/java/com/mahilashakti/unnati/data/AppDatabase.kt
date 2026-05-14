package com.mahilashakti.unnati.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mahilashakti.unnati.data.dao.FinanceDao
import com.mahilashakti.unnati.data.entities.*

@Database(
    entities = [Member::class, SavingsEntry::class, Loan::class, Repayment::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mahila_shakti_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
