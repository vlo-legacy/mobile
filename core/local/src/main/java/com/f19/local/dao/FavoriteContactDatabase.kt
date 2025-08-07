package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.FavoriteContactEntity

@Database(entities = [FavoriteContactEntity::class], version = 2)
abstract class FavoriteContactDatabase : RoomDatabase() {
    abstract fun favoriteContactDAO(): FavoriteContactDAO

    companion object {
        @Volatile
        private var db: FavoriteContactDatabase? = null

        fun getInstance(context: Context): FavoriteContactDatabase {
            Log.d("FavoriteContactDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("FavoriteContactDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("FavoriteContactDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): FavoriteContactDatabase {
            Log.d("FavoriteContactDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                FavoriteContactDatabase::class.java,
                "favorite_contact_local_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("FavoriteContactDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .addMigrations(MIGRATION_1_2)
                .build()
        }

        private fun initializeDatabase() {
            Log.d("FavoriteContactDB", "FavoriteContact database initialized with default data")
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.apply {
                    execSQL("ALTER TABLE favorite_contacts ADD COLUMN orderIndex INTEGER NOT NULL DEFAULT 0")
                }
            }
        }
    }
} 