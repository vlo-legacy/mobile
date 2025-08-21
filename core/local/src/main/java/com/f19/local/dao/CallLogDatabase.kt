package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.entity.CallLogEntity

@Database(entities = [CallLogEntity::class], version = 1)
abstract class CallLogDatabase : RoomDatabase() {
    abstract fun callLogDao(): CallLogDao

    companion object {
        @Volatile
        private var db: CallLogDatabase? = null

        fun getInstance(context: Context): CallLogDatabase {
            Log.d("CallLogDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("CallLogDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("CallLogDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): CallLogDatabase {
            Log.d("CallLogDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                CallLogDatabase::class.java,
                "call_log_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("CallLogDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .build()
        }

        private fun initializeDatabase() {
            Log.d("CallLogDB", "CallLog database initialized")
        }
    }
} 