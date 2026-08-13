package com.osswt.keepspot.data

import android.content.Context
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.StoredItem
import org.json.JSONArray
import org.json.JSONObject

class ItemRepository(context: Context) {
    private val preferences = context.getSharedPreferences("keepspot_items", Context.MODE_PRIVATE)

    fun load(): List<StoredItem> {
        val raw = preferences.getString(KEY_ITEMS, null) ?: return starterItems()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(item.fromJson())
                }
            }
        }.getOrElse { starterItems() }
    }

    fun save(items: List<StoredItem>) {
        val array = JSONArray()
        items.forEach { array.put(it.toJson()) }
        preferences.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    private fun StoredItem.toJson() = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("room", room)
        put("spot", spot)
        put("category", category.name)
        put("note", note)
        put("favorite", favorite)
        put("updatedAt", updatedAt)
        if (lastFoundAt == null) put("lastFoundAt", JSONObject.NULL) else put("lastFoundAt", lastFoundAt)
    }

    private fun JSONObject.fromJson() = StoredItem(
        id = optLong("id", System.nanoTime()),
        name = optString("name"),
        room = optString("room"),
        spot = optString("spot"),
        category = runCatching { ItemCategory.valueOf(optString("category")) }.getOrDefault(ItemCategory.OTHER),
        note = optString("note"),
        favorite = optBoolean("favorite"),
        updatedAt = optLong("updatedAt", System.currentTimeMillis()),
        lastFoundAt = if (isNull("lastFoundAt")) null else optLong("lastFoundAt"),
    )

    companion object {
        private const val KEY_ITEMS = "items_json_v1"

        fun starterItems(): List<StoredItem> {
            val now = System.currentTimeMillis()
            return listOf(
                StoredItem(
                    id = 1,
                    name = "House keys",
                    room = "Entryway",
                    spot = "Oak tray beside the door",
                    category = ItemCategory.ESSENTIALS,
                    favorite = true,
                    note = "Car key is on the same ring.",
                    updatedAt = now,
                    lastFoundAt = now,
                ),
                StoredItem(
                    id = 2,
                    name = "Passport",
                    room = "Bedroom",
                    spot = "Top drawer · blue document pouch",
                    category = ItemCategory.DOCUMENTS,
                    favorite = true,
                    note = "Stored together with travel documents.",
                    updatedAt = now - 90_000,
                ),
                StoredItem(
                    id = 3,
                    name = "USB-C hub",
                    room = "Study",
                    spot = "Desk cabinet · second shelf",
                    category = ItemCategory.TECH,
                    updatedAt = now - 180_000,
                ),
                StoredItem(
                    id = 4,
                    name = "Mini screwdriver set",
                    room = "Storage",
                    spot = "Clear toolbox · front compartment",
                    category = ItemCategory.TOOLS,
                    updatedAt = now - 270_000,
                ),
            )
        }
    }
}
