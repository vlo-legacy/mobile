package com.f19.local.dao

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.BuildConfig
import com.f19.local.entity.CallLogEntity
import com.f19.local.security.SqlCipherKeyManager

@Database(entities = [CallLogEntity::class], version = 1)
abstract class CallLogDatabase : RoomDatabase() {
    abstract fun callLogDao(): CallLogDao

    companion object {
        @Volatile
        private var db: CallLogDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): CallLogDatabase {
            Log.d("CallLogDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("CallLogDB", "Creating new database instance")
                db ?: buildDatabase(context,sharedPreferences).also {
                    db = it
                    Log.d("CallLogDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context,sharedPreferences: SharedPreferences): CallLogDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                CallLogDatabase::class.java,
                "call_log_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
} 