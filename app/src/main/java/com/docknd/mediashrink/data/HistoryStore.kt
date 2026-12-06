package com.docknd.mediashrink.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val uri: String,
    val originalBytes: Long,
    val compressedBytes: Long,
    val createdAt: Long
)

class HistoryStore(context: Context) {
    private val preferences = context.getSharedPreferences("mediashrink_history", Context.MODE_PRIVATE)

    fun load(): List<HistoryEntry> {
        val json = preferences.getString("entries", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                HistoryEntry(
                    uri = item.optString("uri"),
                    originalBytes = item.optLong("original"),
                    compressedBytes = item.optLong("compressed"),
                    createdAt = item.optLong("created")
                ).takeIf { it.uri.isNotBlank() }
            }
        }.getOrDefault(emptyList())
    }

    fun add(entry: HistoryEntry) {
        val entries = (listOf(entry) + load()).take(20)
        val array = JSONArray()
        entries.forEach {
            array.put(JSONObject().apply {
                put("uri", it.uri)
                put("original", it.originalBytes)
                put("compressed", it.compressedBytes)
                put("created", it.createdAt)
            })
        }
        preferences.edit().putString("entries", array.toString()).apply()
    }

    fun clear() {
        preferences.edit().remove("entries").apply()
    }
}
