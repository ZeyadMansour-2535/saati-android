package com.zeyad.saati

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("saati", Context.MODE_PRIVATE)

    var url: String
        get() = p.getString("url", "") ?: ""
        set(v) { p.edit().putString("url", v.trim()).apply() }

    var theme: String
        get() = p.getString("theme", "dark") ?: "dark"
        set(v) { p.edit().putString("theme", v).apply() }

    var lang: String
        get() = p.getString("lang", "ar") ?: "ar"
        set(v) { p.edit().putString("lang", v).apply() }

    var accent: String
        get() = p.getString("accent", "") ?: ""
        set(v) { p.edit().putString("accent", v).apply() }

    var cache: String?
        get() = p.getString("cache", null)
        set(v) { p.edit().putString("cache", v).apply() }

    var queue: String
        get() = p.getString("queue", "[]") ?: "[]"
        set(v) { p.edit().putString("queue", v).apply() }
}

fun parseAccent(raw: String): Accent {
    if (raw.isBlank()) return Accent()
    return try {
        val parts = raw.split(",")
        if (parts.size < 3) return Accent()
        Accent(parts[0].toFloat(), parts[1].toFloat(), parts[2].toFloat())
    } catch (e: Exception) {
        Accent()
    }
}

fun loadQueue(raw: String): List<PendingTask> {
    val out = ArrayList<PendingTask>()
    try {
        val a = JSONArray(raw)
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            out.add(
                PendingTask(
                    uid = o.optString("uid"),
                    task = o.optString("task"),
                    date = o.optString("date"),
                    time = o.optString("time")
                )
            )
        }
    } catch (e: Exception) {
    }
    return out
}

fun encodeQueue(list: List<PendingTask>): String {
    val a = JSONArray()
    for (q in list) {
        val o = JSONObject()
        o.put("uid", q.uid)
        o.put("task", q.task)
        o.put("date", q.date)
        o.put("time", q.time)
        a.put(o)
    }
    return a.toString()
}
