package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.BlockBySerialEntity

@Database(entities = [BlockBySerialEntity::class], version = 1)
abstract class BlockBySerialDatabase : RoomDatabase() {
    abstract fun blockBySerialDAO(): BlockBySerialDAO

    companion object {
        @Volatile
        private var db: BlockBySerialDatabase? = null

        fun getInstance(context: Context): BlockBySerialDatabase {
            Log.d("BlockBySerialDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("BlockBySerialDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("BlockBySerialDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): BlockBySerialDatabase {
            Log.d("BlockBySerialDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                BlockBySerialDatabase::class.java,
                "block_by_serial_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("BlockBySerialDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("BlockBySerialDB", "BlockBySerial database initialized with default data")
        }
    }
} 