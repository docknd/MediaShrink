package com.docknd.mediashrink.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val uri: String,
    val originalBytes: Long,
    val compressedBytes: Long,
    val createdAt: Long,
    val mimeType: String = "image/jpeg"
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
                    createdAt = item.optLong("created"),
                    mimeType = item.optString("mimeType", "image/jpeg").takeIf {
                        it in setOf("image/jpeg", "image/png", "image/webp")
                    } ?: "image/jpeg"
                ).takeIf { it.uri.isNotBlank() }
            }
        }.getOrDefault(emptyList())
    }

    fun add(entry: HistoryEntry) {
        save((listOf(entry) + load()).take(20))
    }

    fun remove(uri: String) {
        save(load().filterNot { it.uri == uri })
    }

    fun clear() {
        preferences.edit().remove("entries").apply()
    }

    private fun save(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.forEach {
            array.put(JSONObject().apply {
                put("uri", it.uri)
                put("original", it.originalBytes)
                put("compressed", it.compressedBytes)
                put("created", it.createdAt)
                put("mimeType", it.mimeType)
            })
        }
        preferences.edit().putString("entries", array.toString()).apply()
    }
}
