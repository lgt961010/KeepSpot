package com.osswt.keepspot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [StoredItemEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class KeepSpotDatabase : RoomDatabase() {
    abstract fun storedItemDao(): StoredItemDao

    companion object {
        private const val DATABASE_NAME = "keepspot.db"

        fun create(context: Context): KeepSpotDatabase = Room.databaseBuilder(
            context.applicationContext,
            KeepSpotDatabase::class.java,
            DATABASE_NAME,
        ).build()
    }
}
