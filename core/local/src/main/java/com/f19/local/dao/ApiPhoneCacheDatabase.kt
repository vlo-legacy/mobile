package com.f19.local.dao

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.BuildConfig
import com.f19.local.model.ApiPhoneCacheEntity
import com.f19.local.security.SqlCipherKeyManager

@Database(entities = [ApiPhoneCacheEntity::class], version = 1)
abstract class ApiPhoneCacheDatabase : RoomDatabase() {
    abstract fun apiPhoneCacheDAO(): ApiPhoneCacheDAO

    companion object {
        @Volatile
        private var db: ApiPhoneCacheDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): ApiPhoneCacheDatabase {
            return db ?: synchronized(this) {
                db
                    ?: buildDatabase(context, sharedPreferences).also {
                        db = it
                }
            }
        }

        private fun buildDatabase(context: Context,sharedPreferences: SharedPreferences): ApiPhoneCacheDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                ApiPhoneCacheDatabase::class.java,
                "api_phone_cache_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
}
