package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.ViewProfileCacheEntity

@Database(entities = [ViewProfileCacheEntity::class], version = 1)
abstract class ViewProfileCacheDatabase : RoomDatabase() {
    abstract fun viewProfileCacheDAO(): ViewProfileCacheDAO

    companion object {
        @Volatile
        private var db: ViewProfileCacheDatabase? = null

        fun getInstance(context: Context): ViewProfileCacheDatabase {
            Log.d("ViewProfileCacheDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("ViewProfileCacheDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("ViewProfileCacheDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): ViewProfileCacheDatabase {
            Log.d("ViewProfileCacheDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                ViewProfileCacheDatabase::class.java,
                "view_profile_cache_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("ViewProfileCacheDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("ViewProfileCacheDB", "ViewProfileCache database initialized with default data")
        }
    }
}
