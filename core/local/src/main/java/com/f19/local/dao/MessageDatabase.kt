package com.f19.local.dao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.f19.local.model.MessageEntity

@Database(
    entities = [MessageEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MessageDatabase : RoomDatabase() {
    
    abstract fun messageDAO(): MessageDAO
    
    companion object {
        @Volatile
        private var INSTANCE: MessageDatabase? = null
        
        fun getDatabase(context: Context): MessageDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MessageDatabase::class.java,
                    "message_database"
                )
                .addMigrations(MIGRATION_1_2)
                .build()
                INSTANCE = instance
                instance
            }
        }
        
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE messages ADD COLUMN isRead INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
