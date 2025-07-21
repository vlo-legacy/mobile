package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.ContactVloBlockEntity

@Database(entities = [ContactVloBlockEntity::class], version = 1)
abstract class ContactVloBlockDatabase : RoomDatabase() {
    abstract fun contactVloBlockDAO(): ContactVloBlockDAO

    companion object {
        @Volatile
        private var db: ContactVloBlockDatabase? = null

        fun getInstance(context: Context): ContactVloBlockDatabase {
            Log.d("ContactVloBlockDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("ContactVloBlockDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("ContactVloBlockDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): ContactVloBlockDatabase {
            Log.d("ContactVloBlockDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                ContactVloBlockDatabase::class.java,
                "contact_vlo_block_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("ContactVloBlockDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("ContactVloBlockDB", "ContactVloBlock database initialized with default data")
        }
    }
} 