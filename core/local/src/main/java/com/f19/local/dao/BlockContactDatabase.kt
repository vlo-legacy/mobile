package com.f19.local.dao

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.f19.local.model.BlockContactEntity

//@Database(entities = [BlockContactEntity::class], version = 1)
//abstract class BlockContactDatabase : RoomDatabase() {
//    abstract fun BlockContactDAO(): BlockContactDAO
//
//    companion object {
//        @Volatile
//        private var db: BlockContactDatabase? = null
//
//        fun getInstance(context: Context): BlockContactDatabase {
//            if (db == null) {
//                db = Room.databaseBuilder(context.applicationContext, BlockContactDatabase::class.java, "block_contact_database.db")
//                    .addCallback(object : Callback() {
//                        override fun onCreate(db: SupportSQLiteDatabase) {
//                            super.onCreate(db)
//                            initializeDatabase()
//                        }
//                    })
//                    .build()
//            }
//            return db!!
//        }
//
//        private fun initializeDatabase() {
//            // Logic khởi tạo database nếu cần
//            Log.d("BlockContactDB", "Database initialized with default data")
//        }
//    }
//}

@Database(entities = [BlockContactEntity::class], version = 1)
abstract class BlockContactDatabase : RoomDatabase() {
    abstract fun BlockContactDAO(): BlockContactDAO

    companion object {
        @Volatile
        private var db: BlockContactDatabase? = null

        fun getInstance(context: Context): BlockContactDatabase {
            Log.d("BlockContactDB", "getInstance called")
            return db ?: synchronized(this) {
                Log.d("BlockContactDB", "Creating new database instance")
                db ?: buildDatabase(context).also {
                    db = it
                    Log.d("BlockContactDB", "Database created: ${db?.isOpen}")
                }
            }
        }

        private fun buildDatabase(context: Context): BlockContactDatabase {
            Log.d("BlockContactDB", "buildDatabase called")
            return Room.databaseBuilder(
                context.applicationContext,
                BlockContactDatabase::class.java,
                "block_contact_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("BlockContactDB", "Database created successfully - onCreate called")
                        initializeDatabase()
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun initializeDatabase() {
            Log.d("BlockContactDB", "Database initialized with default data")
        }
    }
}
