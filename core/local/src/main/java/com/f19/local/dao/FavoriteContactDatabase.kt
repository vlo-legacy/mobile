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
import com.f19.local.model.FavoriteContactEntity
import com.f19.local.security.SqlCipherKeyManager
import com.f19.local.BuildConfig

@Database(entities = [FavoriteContactEntity::class], version = 1)
abstract class FavoriteContactDatabase : RoomDatabase() {
    abstract fun favoriteContactDAO(): FavoriteContactDAO

    companion object {
        @Volatile
        private var db: FavoriteContactDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): FavoriteContactDatabase {
            return db ?: synchronized(this) {
                db ?: buildDatabase(context,sharedPreferences).also {
                    db = it
                }
            }
        }

        private fun buildDatabase(context: Context,sharedPreferences: SharedPreferences): FavoriteContactDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)
            
            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                FavoriteContactDatabase::class.java,
                "favorite_contact_local_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }
            
            return databaseBuilder.build()
        }
    }
} 