package com.osswt.keepspot.model

data class InventorySummary(
    val total: Int,
    val favorites: Int,
    val rooms: Int,
    val foundThisWeek: Int,
)

object InventoryLogic {
    fun filter(
        items: List<StoredItem>,
        query: String,
        room: String?,
        favoritesOnly: Boolean = false,
    ): List<StoredItem> {
        val needle = query.trim().lowercase()
        return items
            .asSequence()
            .filter { room == null || it.room.equals(room, ignoreCase = true) }
            .filter { !favoritesOnly || it.favorite }
            .filter {
                needle.isBlank() || listOf(it.name, it.room, it.spot, it.note, it.category.label)
                    .any { value -> value.lowercase().contains(needle) }
            }
            .sortedWith(compareByDescending<StoredItem> { it.favorite }.thenByDescending { it.updatedAt })
            .toList()
    }

    fun summary(items: List<StoredItem>, now: Long = System.currentTimeMillis()): InventorySummary {
        val weekAgo = now - 7L * 24 * 60 * 60 * 1000
        return InventorySummary(
            total = items.size,
            favorites = items.count { it.favorite },
            rooms = items.map { it.room.trim().lowercase() }.filter { it.isNotBlank() }.toSet().size,
            foundThisWeek = items.count { (it.lastFoundAt ?: 0L) >= weekAgo },
        )
    }

    fun normalizeName(value: String): String = value.trim().replace(Regex("\\s+"), " ").take(60)

    fun normalizeLocation(value: String): String = value.trim().replace(Regex("\\s+"), " ").take(80)
}
