package com.f19.local.dao

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.f19.local.BuildConfig
import com.f19.local.model.BlockContactEntity
import com.f19.local.security.SqlCipherKeyManager

@Database(entities = [BlockContactEntity::class], version = 1)
abstract class BlockContactOffDatabase : RoomDatabase() {
    abstract fun BlockContactOffDAO(): BlockContactOffDAO

    companion object {
        @Volatile
        private var dbOff: BlockContactOffDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): BlockContactOffDatabase {
            return dbOff ?: synchronized(this) {
                dbOff ?: buildDatabase(context, sharedPreferences).also {
                    dbOff = it
                }
            }
        }

        private fun buildDatabase(context: Context, sharedPreferences: SharedPreferences): BlockContactOffDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                BlockContactOffDatabase::class.java,
                "block_contact_protection_off_vlo_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
}
