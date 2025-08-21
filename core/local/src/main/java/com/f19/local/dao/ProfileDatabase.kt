package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.ProfileEntity

@Database(entities = [ProfileEntity::class], version = 1)
abstract class ProfileDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var db: ProfileDatabase? = null

        fun getInstance(context: Context): ProfileDatabase {
            Log.d("ProfileDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("ProfileDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("ProfileDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): ProfileDatabase {
            Log.d("ProfileDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                ProfileDatabase::class.java,
                "profile_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("ProfileDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("ProfileDB", "Profile database initialized")
        }
    }
}
