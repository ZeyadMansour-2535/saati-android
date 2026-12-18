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

    /** لقطة من بيانات كل شهر، عشان الأرشيف يفتح سجل الشهور اللي خلصت */
    var months: String
        get() = p.getString("months", "{}") ?: "{}"
        set(v) { p.edit().putString("months", v).apply() }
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

fun loadMonths(raw: String): LinkedHashMap<String, String> {
    val out = LinkedHashMap<String, String>()
    try {
        val o = JSONObject(if (raw.isBlank()) "{}" else raw)
        val it = o.keys()
        while (it.hasNext()) {
            val k = it.next()
            val v = o.optString(k)
            if (k.isNotBlank() && v.isNotBlank()) out[k] = v
        }
    } catch (e: Exception) {
    }
    return out
}

fun encodeMonths(m: Map<String, String>): String {
    val o = JSONObject()
    for ((k, v) in m) o.put(k, v)
    return o.toString()
}

/** "12/2026" -> 202612 عشان الترتيب */
fun monthKey(m: String): Int {
    val p = m.trim().split("/")
    if (p.size != 2) return 0
    val mo = p[0].toIntOrNull() ?: return 0
    val y = p[1].toIntOrNull() ?: return 0
    if (mo < 1 || mo > 12) return 0
    return y * 100 + mo
}
