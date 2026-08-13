package com.osswt.keepspot.data

import android.content.Context
import android.content.SharedPreferences
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.StoredItem
import org.json.JSONArray
import org.json.JSONObject

class LegacyItemStore(private val preferences: SharedPreferences) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    )

    fun loadOrNull(): List<StoredItem>? {
        val raw = preferences.getString(KEY_ITEMS, null) ?: return null
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    add(array.getJSONObject(index).toStoredItem())
                }
            }
        }.getOrNull()
    }

    fun clear() {
        preferences.edit().remove(KEY_ITEMS).apply()
    }

    private fun JSONObject.toStoredItem() = StoredItem(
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
        const val PREFERENCES_NAME = "keepspot_items"
        const val KEY_ITEMS = "items_json_v1"
    }
}
