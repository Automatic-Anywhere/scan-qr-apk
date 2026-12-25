package com.example.scanqr.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [QrHistory::class], version = 1, exportSchema = false)
abstract class QrHistoryDatabase : RoomDatabase() {

    abstract fun qrHistoryDao(): QrHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: QrHistoryDatabase? = null

        fun getInstance(context: Context): QrHistoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QrHistoryDatabase::class.java,
                    "qr_history.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
