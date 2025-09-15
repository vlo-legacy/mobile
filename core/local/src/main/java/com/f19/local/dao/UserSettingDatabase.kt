package com.f19.local.dao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.f19.local.model.UserSettingEntity
import android.content.Context
import android.content.SharedPreferences
import com.f19.local.BuildConfig
import com.f19.local.security.SqlCipherKeyManager

@Database(entities = [UserSettingEntity::class], version = 1)
abstract class UserSettingDatabase : RoomDatabase() {
    abstract fun userSettingDao(): UserSettingDAO
    
    companion object {
        @Volatile
        private var db: UserSettingDatabase? = null

        fun getInstance(context: Context,sharedPreferences: SharedPreferences): UserSettingDatabase {
            return db ?: synchronized(this) {
                db ?: buildDatabase(context,sharedPreferences).also {
                    db = it
                }
            }
        }

        private fun buildDatabase(context: Context,sharedPreferences: SharedPreferences): UserSettingDatabase {
            System.loadLibrary("sqlcipher")
            val sqlCipherKeyManager = SqlCipherKeyManager(sharedPreferences)

            val databaseBuilder = Room.databaseBuilder(
                context.applicationContext,
                UserSettingDatabase::class.java,
                "user_setting_database"
            )

            if (!BuildConfig.DEBUG) {
                databaseBuilder.openHelperFactory(sqlCipherKeyManager.getSupportFactory())
            }

            return databaseBuilder.build()
        }
    }
}