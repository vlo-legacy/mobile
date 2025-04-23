package com.f19.local.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.f19.local.model.QuoteEntity

@Database(entities = [QuoteEntity::class], version = 1)
abstract class QuoteDatabase : RoomDatabase() {
    abstract fun quoteDao(): QuoteDAO
}