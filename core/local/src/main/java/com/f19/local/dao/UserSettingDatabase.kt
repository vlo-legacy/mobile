package com.f19.local.dao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.f19.local.model.UserSettingEntity
import android.content.Context

@Database(entities = [UserSettingEntity::class], version = 4)
abstract class UserSettingDatabase : RoomDatabase() {
    abstract fun userSettingDao(): UserSettingDAO
    
    companion object {
        @Volatile
        private var db: UserSettingDatabase? = null

        fun getInstance(context: Context): UserSettingDatabase {
            return db ?: synchronized(this) {
                db ?: buildDatabase(context).also {
                    db = it
                }
            }
        }

        private fun buildDatabase(context: Context): UserSettingDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                UserSettingDatabase::class.java,
                "user_setting_database"
            ).build()
        }
    }
}