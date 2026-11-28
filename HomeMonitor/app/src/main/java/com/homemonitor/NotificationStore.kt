package com.homemonitor

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * NotificationStore
 *
 * Persists notifications captured by [NotificationListener] so they can be
 * queried later (up to 48 hours) from the Telegram command handler.
 * Backed by SharedPreferences and capped in size to keep memory low.
 */
object NotificationStore {

    private const val PREFS      = "opx_notifications"
    private const val KEY        = "entries"
    private const val MAX_AGE_MS = 48L * 60L * 60L * 1000L
    private const val MAX_COUNT  = 500
    private val lock = Any()

    data class Entry(
        val pkg:     String,
        val app:     String,
        val title:   String,
        val text:    String,
        val timeMs:  Long
    )

    fun add(
        context: Context,
        pkg:     String,
        app:     String,
        title:   String,
        text:    String,
        timeMs:  Long = System.currentTimeMillis()
    ) {
        synchronized(lock) {
            val arr = load(context)
            arr.put(JSONObject().apply {
                put("pkg", pkg)
                put("app", app)
                put("title", title)
                put("text", text)
                put("time", timeMs)
            })
            save(context, prune(arr))
        }
    }

    fun recent(context: Context): List<Entry> {
        synchronized(lock) {
            val arr = prune(load(context))
            save(context, arr)
            val cutoff = System.currentTimeMillis() - MAX_AGE_MS
            val out = mutableListOf<Entry>()
            for (i in arr.length() - 1 downTo 0) {
                val o = arr.getJSONObject(i)
                val t = o.optLong("time")
                if (t < cutoff) continue
                out.add(
                    Entry(
                        pkg    = o.optString("pkg"),
                        app    = o.optString("app", "Unknown"),
                        title  = o.optString("title"),
                        text   = o.optString("text"),
                        timeMs = t
                    )
                )
            }
            return out
        }
    }

    fun clear(context: Context) {
        synchronized(lock) { save(context, JSONArray()) }
    }

    private fun prune(arr: JSONArray): JSONArray {
        val cutoff = System.currentTimeMillis() - MAX_AGE_MS
        val start  = maxOf(0, arr.length() - MAX_COUNT)
        val kept   = JSONArray()
        for (i in start until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optLong("time") >= cutoff) kept.put(o)
        }
        return kept
    }

    private fun load(context: Context): JSONArray {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return JSONArray()
        return try {
            JSONArray(raw)
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun save(context: Context, arr: JSONArray) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, arr.toString())
            .apply()
    }
}
