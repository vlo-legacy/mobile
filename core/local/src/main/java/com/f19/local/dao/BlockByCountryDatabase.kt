package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.BlockByCountryEntity

@Database(entities = [BlockByCountryEntity::class], version = 1)
abstract class BlockByCountryDatabase : RoomDatabase() {
    abstract fun blockByCountryDAO(): BlockByCountryDAO

    companion object {
        @Volatile
        private var db: BlockByCountryDatabase? = null

        fun getInstance(context: Context): BlockByCountryDatabase {
            Log.d("BlockByCountryDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("BlockByCountryDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("BlockByCountryDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): BlockByCountryDatabase {
            Log.d("BlockByCountryDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                BlockByCountryDatabase::class.java,
                "block_by_country_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("BlockByCountryDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("BlockByCountryDB", "BlockByCountry database initialized with default data")
        }
    }
} 