package com.osswt.keepspot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [StoredItemEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class KeepSpotDatabase : RoomDatabase() {
    abstract fun storedItemDao(): StoredItemDao

    companion object {
        private const val DATABASE_NAME = "keepspot.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE stored_items ADD COLUMN photoPath TEXT")
            }
        }

        fun create(context: Context): KeepSpotDatabase = Room.databaseBuilder(
            context.applicationContext,
            KeepSpotDatabase::class.java,
            DATABASE_NAME,
        ).addMigrations(MIGRATION_1_2).build()
    }
}
