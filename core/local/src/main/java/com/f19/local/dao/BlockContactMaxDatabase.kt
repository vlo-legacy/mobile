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
abstract class BlockContactMaxDatabase : RoomDatabase() {
    abstract fun BlockContactMaxDAO(): BlockContactMaxDAO

    companion object {
        @Volatile
        private var dbMax: BlockContactMaxDatabase? = null

        fun getInstance(
            context: Context,
            sharedPreferences: SharedPreferences
        ): BlockContactMaxDatabase {
            return dbMax ?: synchronized(this) {
                dbMax ?: buildDatabase(context, sharedPreferences).also {
                    dbMax = it
                }
            }
        }

        private fun buildDatabase(
            context: Context,
            sharedPreferences: SharedPreferences
        ): BlockContactMaxDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                BlockContactMaxDatabase::class.java,
                "block_contact_protection_maximum_vlo_database.db"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
}