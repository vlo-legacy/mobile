package com.f19.local.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.f19.local.model.CachedMessageEntity

@Database(entities = [CachedMessageEntity::class], version = 1)
abstract class CachedMessageDatabase : RoomDatabase() {
    abstract fun cachedMessageDao(): CachedMessageDAO
}
