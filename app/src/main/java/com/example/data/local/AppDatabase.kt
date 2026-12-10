package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DebtEntity
import com.example.data.model.MoneyTxEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.WorkRecordEntity

@Database(
    entities = [
        WorkRecordEntity::class,
        MoneyTxEntity::class,
        ReminderEntity::class,
        DebtEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sabieh_work.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
