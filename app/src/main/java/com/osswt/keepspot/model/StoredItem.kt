package com.osswt.keepspot.model

data class StoredItem(
    val id: Long,
    val name: String,
    val room: String,
    val spot: String,
    val category: ItemCategory,
    val note: String = "",
    val favorite: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val lastFoundAt: Long? = null,
    val photoPath: String? = null,
)

enum class ItemCategory(val label: String, val emoji: String) {
    ESSENTIALS("Essentials", "🔑"),
    DOCUMENTS("Documents", "📄"),
    TECH("Tech", "🎧"),
    TOOLS("Tools", "🧰"),
    HOME("Home", "🏠"),
    OTHER("Other", "📦"),
}

object Rooms {
    val defaults = listOf("Entryway", "Living room", "Bedroom", "Kitchen", "Study", "Storage")
}
