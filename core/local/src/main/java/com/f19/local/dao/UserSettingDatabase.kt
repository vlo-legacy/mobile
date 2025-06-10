package com.f19.local.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.f19.local.model.UserSettingEntity

@Database(entities = [UserSettingEntity::class], version = 1)
abstract class UserSettingDatabase : RoomDatabase() {
    abstract fun userSettingDao(): UserSettingDAO
}