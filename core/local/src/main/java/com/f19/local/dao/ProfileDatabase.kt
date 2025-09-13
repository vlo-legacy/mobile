package com.f19.local.dao

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.BuildConfig
import com.f19.local.model.ProfileEntity
import com.f19.local.security.SqlCipherKeyManager

@Database(entities = [ProfileEntity::class], version = 1)
abstract class ProfileDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var db: ProfileDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): ProfileDatabase {
            return db ?: synchronized(this) {
                db ?: buildDatabase(context,sharedPreferences).also {
                    db = it
                }
            }
        }

        private fun buildDatabase(context: Context,sharedPreferences: SharedPreferences): ProfileDatabase {
//            return Room.databaseBuilder(
//                context.applicationContext,
//                ProfileDatabase::class.java,
//                "profile_database.db"
//            )
//                .build()

            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                ProfileDatabase::class.java,
                "profile_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
}
