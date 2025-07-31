package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.BlockContactEntity

@Database(entities = [BlockContactEntity::class], version = 1)
abstract class BlockContactDatabase : RoomDatabase() {
    abstract fun BlockContactDAO(): BlockContactDAO

    companion object {
        @Volatile
        private var dbOff: BlockContactDatabase? = null
        @Volatile
        private var dbBasic: BlockContactDatabase? = null
        @Volatile
        private var dbMaximum: BlockContactDatabase? = null

        fun getInstance(context: Context, protectionLevel: String): BlockContactDatabase {
            Log.d("BlockContactDB", "getInstance called for protection level: $protectionLevel")
            return when (protectionLevel.uppercase()) {
                "OFF" -> getOffInstance(context)
                "BASIC" -> getBasicInstance(context)
                "MAXIMUM" -> getMaximumInstance(context)
                else -> {
                    Log.w("BlockContactDB", "Unknown protection level: $protectionLevel, defaulting to OFF")
                    getOffInstance(context)
                }
            }
        }

        private fun getOffInstance(context: Context): BlockContactDatabase {
            return dbOff ?: synchronized(this) {
                Log.d("BlockContactDB", "Creating new OFF database instance")
                dbOff ?: buildDatabase(context, "OFF").also {
                    dbOff = it
                    Log.d("BlockContactDB", "OFF Database created: ${dbOff?.isOpen}")
                }
            }
        }

        private fun getBasicInstance(context: Context): BlockContactDatabase {
            return dbBasic ?: synchronized(this) {
                Log.d("BlockContactDB", "Creating new BASIC database instance")
                dbBasic ?: buildDatabase(context, "BASIC").also {
                    dbBasic = it
                    Log.d("BlockContactDB", "BASIC Database created: ${dbBasic?.isOpen}")
                }
            }
        }

        private fun getMaximumInstance(context: Context): BlockContactDatabase {
            return dbMaximum ?: synchronized(this) {
                Log.d("BlockContactDB", "Creating new MAXIMUM database instance")
                dbMaximum ?: buildDatabase(context, "MAXIMUM").also {
                    dbMaximum = it
                    Log.d("BlockContactDB", "MAXIMUM Database created: ${dbMaximum?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context, protectionLevel: String): BlockContactDatabase {
            Log.d("BlockContactDB", "buildDatabase called for protection level: $protectionLevel")
            val databaseName = when (protectionLevel.uppercase()) {
                "OFF" -> "block_contact_protection_off_vlo_database.db"
                "BASIC" -> "block_contact_protection_basic_vlo_database.db"
                "MAXIMUM" -> "block_contact_protection_maximum_vlo_database.db"
                else -> "block_contact_protection_off_vlo_database.db"
            }
            
            return Room.databaseBuilder(
                context.applicationContext,
                BlockContactDatabase::class.java,
                databaseName
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("BlockContactDB", "Database created successfully for $protectionLevel - onCreate called")
                        initializeDatabase(protectionLevel)
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase(protectionLevel: String) {
            Log.d("BlockContactDB", "Database initialized with default data for protection level: $protectionLevel")
        }

        // Helper method to close all databases (useful for testing or cleanup)
        fun closeAllDatabases() {
            dbOff?.close()
            dbBasic?.close()
            dbMaximum?.close()
            dbOff = null
            dbBasic = null
            dbMaximum = null
            Log.d("BlockContactDB", "All databases closed")
        }
    }
}
