package com.f19.local.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.f19.local.model.BlockContactEntity

@Database(entities = [BlockContactEntity::class], version = 1)
abstract class BlockContactDatabase : RoomDatabase() {
    abstract fun blockContactDAO(): BlockContactDAO
}