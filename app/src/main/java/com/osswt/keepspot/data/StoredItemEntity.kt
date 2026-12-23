package com.osswt.keepspot.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.StoredItem

@Entity(tableName = "stored_items")
data class StoredItemEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val room: String,
    val spot: String,
    val category: String,
    val note: String,
    val favorite: Boolean,
    val updatedAt: Long,
    val lastFoundAt: Long?,
    val photoPath: String?,
)

fun StoredItemEntity.toDomain() = StoredItem(
    id = id,
    name = name,
    room = room,
    spot = spot,
    category = runCatching { ItemCategory.valueOf(category) }.getOrDefault(ItemCategory.OTHER),
    note = note,
    favorite = favorite,
    updatedAt = updatedAt,
    lastFoundAt = lastFoundAt,
    photoPath = photoPath,
)

fun StoredItem.toEntity() = StoredItemEntity(
    id = id,
    name = name,
    room = room,
    spot = spot,
    category = category.name,
    note = note,
    favorite = favorite,
    updatedAt = updatedAt,
    lastFoundAt = lastFoundAt,
    photoPath = photoPath,
)
