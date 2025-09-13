package com.f19.local.dao

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.BuildConfig
import com.f19.local.model.ContactVloBlockEntity
import com.f19.local.security.SqlCipherKeyManager

@Database(entities = [ContactVloBlockEntity::class], version = 3)
abstract class ContactVloBlockDatabase : RoomDatabase() {
    abstract fun contactVloBlockDAO(): ContactVloBlockDAO

    companion object {
        @Volatile
        private var db: ContactVloBlockDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): ContactVloBlockDatabase {
            return db ?: synchronized(this) {
                db ?: buildDatabase(context,sharedPreferences).also {
                    db = it
                }
            }
        }

        private fun buildDatabase(context: Context,sharedPreferences: SharedPreferences): ContactVloBlockDatabase {
//            return Room.databaseBuilder(
//                context.applicationContext,
//                ContactVloBlockDatabase::class.java,
//                "contact_vlo_block_database.db"
//            )
//                .build()
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                ContactVloBlockDatabase::class.java,
                "contact_vlo_block_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
} 