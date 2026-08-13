package com.osswt.keepspot.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StoredItemDao {
    @Query("SELECT * FROM stored_items")
    fun observeAll(): Flow<List<StoredItemEntity>>

    @Query("SELECT COUNT(*) FROM stored_items")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(item: StoredItemEntity)

    @Upsert
    suspend fun upsertAll(items: List<StoredItemEntity>)

    @Query("DELETE FROM stored_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}
