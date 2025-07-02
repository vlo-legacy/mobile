package com.f19.local.dao

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.BlockContactEntity

@Database(entities = [BlockContactEntity::class], version = 1)
abstract class BlockContactDatabase : RoomDatabase() {
    abstract fun BlockContactDAO(): BlockContactDAO

    companion object {
        private var db: BlockContactDatabase? = null

        fun getInstance(context: Context): BlockContactDatabase {
            if (db == null) {
                db = Room.databaseBuilder(context.applicationContext, BlockContactDatabase::class.java, "block_contact_database.db")
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                        }
                    })
                    .build()
            }
            return db!!
        }
    }
}