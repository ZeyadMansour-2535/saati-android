package com.zeyad.saati

import org.json.JSONArray
import org.json.JSONObject

data class MissDay(val date: String, val label: String)

data class DayLog(
    val date: String,
    val label: String,
    val inT: String,
    val out: String,
    val hours: String,
    val vac: Boolean
) {
    /** يوم ضبل = اليوم اللي ساعاته أكتر من أقصى يوم عادي في الشيت */
    val double: Boolean get() = isDoubleShift(hours)
}

/** نفس تعريف السكربت: اليوم العادي لحد 10 ساعات، واليوم الضبل 15 ساعة. */
const val MAX_NORMAL_HOURS = 10.0

/** بيقرا رقم الساعات زي ما بييجي من الشيت (8.67 أو ٨٫٦٧ أو "8,67"). */
fun parseNum(s: String?): Double? {
    val raw = (s ?: "").trim()
    if (raw.isBlank()) return null
    val sb = StringBuilder()
    for (ch in raw) {
        val ar = "٠١٢٣٤٥٦٧٨٩".indexOf(ch)
        when {
            ar >= 0 -> sb.append(ar)
            ch in '0'..'9' -> sb.append(ch)
            ch == '.' || ch == ',' || ch == '٫' || ch == '٬' -> sb.append('.')
        }
    }
    val out = sb.toString()
    if (out.isBlank()) return null
    return out.toDoubleOrNull()
}

/** اليوم ضبل لما ساعاته تعدّي أقصى يوم عادي (10 ساعات). */
fun isDoubleShift(hours: String?): Boolean {
    val v = parseNum(hours) ?: return false
    return v > MAX_NORMAL_HOURS + 0.001
}

data class ShiftInfo(
    val today: String = "",
    val yesterday: String = "",
    val now: String = "",
    val inT: String = "",
    val out: String = "",
    val yIn: String = "",
    val yOut: String = "",
    val openYesterday: Boolean = false,
    val vacation: Boolean = false,
    val nudgeIn: Boolean = false,
    val nudgeOut: Boolean = false
)

data class PlanInfo(
    val target: String = "-",
    val hoursLeft: String = "-",
    val daysLeft: String = "-",
    val line: String = "-",
    val sub: String = "",
    val mode: String = ""
)

data class Dash(
    val month: String = "",
    val hours: String = "",
    val rate: String = "",
    val pay: String = "",
    val payNet: String = "",
    val left300: String = "",
    val left208: String = "",
    val pay300: String = "",
    val pay208: String = "",
    val pct: Int = 0,
    val offDays: Int? = null,
    val offMarked: Int? = null,
    val shift: ShiftInfo = ShiftInfo(),
    val missing: List<MissDay> = emptyList(),
    val days: List<DayLog> = emptyList(),
    val vacations: List<MissDay> = emptyList()
)

data class TaskItem(
    val row: Int,
    val date: String,
    val time: String,
    val task: String,
    val done: Boolean,
    val doneDate: String,
    val today: Boolean
)

data class Archive(val month: String, val until: String)

data class Payload(
    val ok: Boolean = false,
    val error: String = "",
    val updated: String = "",
    val data: Dash = Dash(),
    val plan: PlanInfo = PlanInfo(),
    val tasks: List<TaskItem> = emptyList(),
    val archive: Archive? = null
)

fun jo(text: String?): JSONObject? {
    if (text == null) return null
    return try {
        JSONObject(text)
    } catch (e: Exception) {
        null
    }
}

fun jstr(o: JSONObject?, k: String, d: String = ""): String {
    if (o == null || !o.has(k) || o.isNull(k)) return d
    val v = o.opt(k) ?: return d
    if (v is String) return v
    if (v is Number) {
        val dbl = v.toDouble()
        if (dbl == Math.floor(dbl) && !dbl.isInfinite()) return v.toLong().toString()
        return v.toString()
    }
    if (v is Boolean) return if (v) "true" else "false"
    return v.toString()
}

fun jbool(o: JSONObject?, k: String): Boolean {
    if (o == null || !o.has(k) || o.isNull(k)) return false
    return o.optBoolean(k, false)
}

fun jintOrNull(o: JSONObject?, k: String): Int? {
    if (o == null || !o.has(k) || o.isNull(k)) return null
    return try {
        o.optInt(k)
    } catch (e: Exception) {
        null
    }
}

private fun arr(o: JSONObject?, k: String): JSONArray? {
    if (o == null || !o.has(k) || o.isNull(k)) return null
    return o.optJSONArray(k)
}

fun parsePayload(root: JSONObject): Payload {
    val d = root.optJSONObject("data") ?: JSONObject()
    val pl = root.optJSONObject("plan") ?: JSONObject()
    val sh = d.optJSONObject("shift") ?: JSONObject()

    val shift = ShiftInfo(
        today = jstr(sh, "today"),
        yesterday = jstr(sh, "yesterday"),
        now = jstr(sh, "now"),
        inT = jstr(sh, "in"),
        out = jstr(sh, "out"),
        yIn = jstr(sh, "yIn"),
        yOut = jstr(sh, "yOut"),
        openYesterday = jbool(sh, "openYesterday"),
        vacation = jbool(sh, "vacation"),
        nudgeIn = jbool(sh, "nudgeIn"),
        nudgeOut = jbool(sh, "nudgeOut")
    )

    val missing = ArrayList<MissDay>()
    arr(d, "missing")?.let { a ->
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            missing.add(MissDay(jstr(o, "date"), jstr(o, "label")))
        }
    }

    val vacations = ArrayList<MissDay>()
    arr(d, "vacations")?.let { a ->
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            vacations.add(MissDay(jstr(o, "date"), jstr(o, "label")))
        }
    }

    val days = ArrayList<DayLog>()
    arr(d, "days")?.let { a ->
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            days.add(
                DayLog(
                    date = jstr(o, "date"),
                    label = jstr(o, "label"),
                    inT = jstr(o, "in"),
                    out = jstr(o, "out"),
                    hours = jstr(o, "hours"),
                    vac = jbool(o, "vac")
                )
            )
        }
    }

    val tasks = ArrayList<TaskItem>()
    arr(root, "tasks")?.let { a ->
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            tasks.add(
                TaskItem(
                    row = o.optInt("row", 0),
                    date = jstr(o, "date"),
                    time = jstr(o, "time"),
                    task = jstr(o, "task"),
                    done = jbool(o, "done"),
                    doneDate = jstr(o, "doneDate"),
                    today = jbool(o, "today")
                )
            )
        }
    }

    var archive: Archive? = null
    if (root.has("archive") && !root.isNull("archive")) {
        val a = root.optJSONObject("archive")
        if (a != null) archive = Archive(jstr(a, "month"), jstr(a, "until"))
    }

    val dash = Dash(
        month = jstr(d, "month"),
        hours = jstr(d, "hours"),
        rate = jstr(d, "rate"),
        pay = jstr(d, "pay"),
        payNet = jstr(d, "payNet"),
        left300 = jstr(d, "left300"),
        left208 = jstr(d, "left208"),
        pay300 = jstr(d, "pay300"),
        pay208 = jstr(d, "pay208"),
        pct = jintOrNull(d, "pct") ?: 0,
        offDays = jintOrNull(d, "offDays"),
        offMarked = jintOrNull(d, "offMarked"),
        shift = shift,
        missing = missing,
        days = days,
        vacations = vacations
    )

    val plan = PlanInfo(
        target = jstr(pl, "target", "-"),
        hoursLeft = jstr(pl, "hoursLeft", "-"),
        daysLeft = jstr(pl, "daysLeft", "-"),
        line = jstr(pl, "line", "-"),
        sub = jstr(pl, "sub"),
        mode = jstr(pl, "mode")
    )

    return Payload(
        ok = root.optBoolean("ok", false),
        error = jstr(root, "error"),
        updated = jstr(root, "updated"),
        data = dash,
        plan = plan,
        tasks = tasks,
        archive = archive
    )
}

/* ===================== مكتبة الشهور ===================== */

data class MonthEntry(val month: String, val hours: String, val pay: String)

data class MonthView(
    val month: String = "",
    val hours: String = "",
    val pay: String = "",
    val payNet: String = "",
    val days: List<DayLog> = emptyList(),
    val missing: List<MissDay> = emptyList(),
    val vacations: List<MissDay> = emptyList()
)

private fun parseMissList(a: JSONArray?): List<MissDay> {
    val out = ArrayList<MissDay>()
    if (a != null) for (i in 0 until a.length()) {
        val o = a.optJSONObject(i) ?: continue
        out.add(MissDay(jstr(o, "date"), jstr(o, "label")))
    }
    return out
}

private fun parseDayList(a: JSONArray?): List<DayLog> {
    val out = ArrayList<DayLog>()
    if (a != null) for (i in 0 until a.length()) {
        val o = a.optJSONObject(i) ?: continue
        out.add(
            DayLog(
                date = jstr(o, "date"),
                label = jstr(o, "label"),
                inT = jstr(o, "in"),
                out = jstr(o, "out"),
                hours = jstr(o, "hours"),
                vac = jbool(o, "vac")
            )
        )
    }
    return out
}

/** {"ok":true,"months":[{"month":"12/2026","hours":"219.2","pay":"3,371.54"}]} */
fun parseMonths(root: JSONObject): List<MonthEntry> {
    val out = ArrayList<MonthEntry>()
    val a = arr(root, "months") ?: return out
    for (i in 0 until a.length()) {
        val o = a.optJSONObject(i) ?: continue
        val m = jstr(o, "month")
        if (m.isBlank()) continue
        out.add(MonthEntry(m, jstr(o, "hours"), jstr(o, "pay")))
    }
    return out
}

/** {"ok":true,"month":"12/2026","hours":"...","pay":"...","days":[...],"missing":[...]} */
fun parseMonthView(root: JSONObject): MonthView {
    return MonthView(
        month = jstr(root, "month"),
        hours = jstr(root, "hours"),
        pay = jstr(root, "pay"),
        payNet = jstr(root, "payNet"),
        days = parseDayList(arr(root, "days")),
        missing = parseMissList(arr(root, "missing")),
        vacations = parseMissList(arr(root, "vacations"))
    )
}
