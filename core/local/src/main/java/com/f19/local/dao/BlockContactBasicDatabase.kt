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
abstract class BlockContactBasicDatabase : RoomDatabase() {
    abstract fun BlockContactBasicDAO(): BlockContactBasicDAO

    companion object {
        @Volatile
        private var dbBasic: BlockContactBasicDatabase? = null

        fun getInstance(
            context: Context,
            sharedPreferences: SharedPreferences
        ): BlockContactBasicDatabase {
            return dbBasic ?: synchronized(this) {
                dbBasic ?: buildDatabase(context, sharedPreferences).also {
                    dbBasic = it
                }
            }
        }

        private fun buildDatabase(
            context: Context,
            sharedPreferences: SharedPreferences
        ): BlockContactBasicDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                BlockContactBasicDatabase::class.java,
                "block_contact_protection_basic_vlo_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
}