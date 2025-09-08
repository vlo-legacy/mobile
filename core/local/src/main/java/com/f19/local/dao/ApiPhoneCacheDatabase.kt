package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.ApiPhoneCacheEntity

@Database(entities = [ApiPhoneCacheEntity::class], version = 1)
abstract class ApiPhoneCacheDatabase : RoomDatabase() {
    abstract fun apiPhoneCacheDAO(): ApiPhoneCacheDAO

    companion object {
        @Volatile
        private var db: ApiPhoneCacheDatabase? = null

        fun getInstance(context: Context): ApiPhoneCacheDatabase {
            Log.d("ApiPhoneCacheDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("ApiPhoneCacheDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("ApiPhoneCacheDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): ApiPhoneCacheDatabase {
            Log.d("ApiPhoneCacheDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                ApiPhoneCacheDatabase::class.java,
                "api_phone_cache_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("ApiPhoneCacheDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("ApiPhoneCacheDB", "ApiPhoneCache database initialized with default data")
        }
    }
}
