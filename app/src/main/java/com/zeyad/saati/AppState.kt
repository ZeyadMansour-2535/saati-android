package com.zeyad.saati

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Calendar

data class PendingTask(val uid: String, val task: String, val date: String, val time: String)

data class ShiftTarget(
    val date: String = "",
    val label: String = "",
    val edit: Boolean = false,
    /** يوم فات بيتسجل لأول مرة (مش تعديل على تسجيل موجود) */
    val miss: Boolean = false,
    val useY: Boolean = false,
    val origIn: String = "",
    val origOut: String = "",
    val inOn: Boolean = true,
    val outOn: Boolean = false,
    val inH: Int = 12,
    val inM: Int = 0,
    val inP: String = "م",
    val outH: Int = 12,
    val outM: Int = 0,
    val outP: String = "ص"
)

data class DayTarget(val date: String = "", val label: String = "", val on: Boolean = true)

/**
 * الشيفت اللي التطبيق شغال عليه دلوقتي.
 * اليوم ما بيقفلش الساعة 12 بالليل — بيفضل مفتوح لحد 2 الصبح،
 * وبعد كده بس بيقلب على اليوم الجديد.
 */
data class ShiftView(
    val date: String = "",
    val inT: String = "",
    val out: String = "",
    val useY: Boolean = false
) {
    val isOpen: Boolean get() = inT.isNotBlank() && out.isBlank()
}

class AppState(val ctx: Context) {
    private val store = Store(ctx)
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    var url by mutableStateOf(store.url)
        private set
    var theme by mutableStateOf(if (store.theme == "light") "light" else "dark")
        private set
    var lang by mutableStateOf(if (store.lang == "en") "en" else "ar")
        private set
    var accent by mutableStateOf(parseAccent(store.accent))
        private set
    var payload by mutableStateOf<Payload?>(null)
        private set
    var offline by mutableStateOf(false)
        private set
    var loading by mutableStateOf(false)
        private set
    var screen by mutableStateOf("main")
    var sheet by mutableStateOf("")

    /* ---------- الرجوع خطوة خطوة ---------- */

    /** كل مكان اتفتح بيتسجل هنا، والرجوع بيرجع للي قبله بالظبط */
    private val navStack = mutableStateListOf<Pair<String, String>>()

    fun openSheet(name: String) {
        if (sheet == name) return
        navStack.add(screen to sheet)
        sheet = name
    }

    fun closeSheet() {
        if (sheet.isBlank()) return
        if (navStack.isNotEmpty()) {
            val top = navStack.removeAt(navStack.lastIndex)
            screen = top.first
            sheet = top.second
        } else {
            sheet = ""
        }
    }

    fun goScreen(name: String) {
        if (screen == name && sheet.isBlank()) return
        navStack.add(screen to sheet)
        sheet = ""
        screen = name
    }

    /** الرجوع لخطوة واحدة: الشيت يتقفل، أو الشاشة ترجع للي فتحها */
    fun goBack() {
        if (navStack.isNotEmpty()) {
            val top = navStack.removeAt(navStack.lastIndex)
            screen = top.first
            sheet = top.second
        } else {
            sheet = ""
            screen = "main"
        }
    }

    /** تنقّل بالتابات: كل تاب جذر، مش بيتراكم على اللي قبله */
    fun tabTo(name: String) {
        navStack.clear()
        sheet = ""
        if (name == "month") {
            val m = payload?.data?.month.orEmpty()
            if (m.isNotBlank() && m != viewMonth) {
                viewMonth = m
                monthView = null
            }
            if (monthView == null) refreshMonth()
        }
        if (name == "revenue") refreshRevenue()
        screen = name
    }

    fun resetTo(name: String) {
        navStack.clear()
        sheet = ""
        screen = name
    }
    var toastMsg by mutableStateOf("")
        private set
    var toastId by mutableStateOf(0)
        private set
    var setupErr by mutableStateOf("")
    var queue by mutableStateOf(loadQueue(store.queue))
        private set
    var shiftTarget by mutableStateOf(ShiftTarget())
    var dayTarget by mutableStateOf(DayTarget())
    var busy by mutableStateOf("")
        private set
    var lastError by mutableStateOf("")
        private set
    var hideNumbers by mutableStateOf(false)

    var archiveMonth by mutableStateOf("")

    /* ---------- الإيرادات ---------- */
    var revenue by mutableStateOf<RevenueMonth?>(null)
    var revenueBusy by mutableStateOf(false)
    var revenueDate by mutableStateOf("")
    var revenueLabel by mutableStateOf("")
    var revEdits by mutableStateOf<List<RevEdit>>(emptyList())
    var revDayConfirm by mutableStateOf(false)
    var revNote by mutableStateOf("")
    var revBusy by mutableStateOf(false)

    /* ---------- مكتبة الشهور ---------- */
    var months by mutableStateOf<List<MonthEntry>>(emptyList())
    var monthsBusy by mutableStateOf(false)
    var viewMonth by mutableStateOf("")
    var monthView by mutableStateOf<MonthView?>(null)
    var monthBusy by mutableStateOf(false)

    var firstName by mutableStateOf(store.firstName)
    var familyName by mutableStateOf(store.familyName)
    var phone by mutableStateOf(store.phone)
    var showPhone by mutableStateOf(store.showPhone)
    var avatar by mutableStateOf(store.avatar)
        private set

    fun toggleHide() {
        hideNumbers = !hideNumbers
    }

    /** بيخفي الأرقام (فلوس وساعات) وسايب الكلام زي ما هو */
    fun show(v: String?): String {
        val text = v ?: return ""
        if (!hideNumbers) return text
        return text.replace(Regex("[0-9٠-٩][0-9٠-٩,.٫٬]*"), "•••")
    }

    private var flushing = false

    init {
        Lang.en = lang == "en"
        val c = store.cache
        if (c != null && url.isNotBlank()) {
            val o = jo(c)
            if (o != null) {
                val p = parsePayload(o)
                if (p.ok) payload = p
            }
        }
    }

    fun shiftView(): ShiftView {
        val s = payload?.data?.shift ?: ShiftInfo()
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val useY = useYesterdayShift(h)
        val date = if (useY) s.yesterday else s.today
        val inT = if (useY) s.yIn else s.inT
        val out = if (useY) s.yOut else s.out
        return ShiftView(date, inT, out, useY)
    }

    /** ساعات الشيفت المفتوح: من صف اليوم في الشيت، أو محسوبة من الحضور والانصراف */
    fun shiftHours(v: ShiftView): String {
        val row = payload?.data?.days?.firstOrNull { it.date == v.date }
        if (row != null && row.hours.isNotBlank()) return row.hours
        if (v.inT.isBlank() || v.out.isBlank()) return ""
        val a = parseT(v.inT) ?: return ""
        val b = parseT(v.out) ?: return ""
        val am = minutesOf(to24(a.h, a.m, a.p)) ?: return ""
        val bm = minutesOf(to24(b.h, b.m, b.p)) ?: return ""
        var d = bm - am
        if (d <= 0) d += 24 * 60
        return String.format(java.util.Locale.US, "%.2f", d / 60.0)
    }

    fun isShiftDouble(v: ShiftView): Boolean = isDoubleShift(shiftHours(v))

    fun isVacation(date: String): Boolean =
        payload?.data?.vacations?.any { it.date == date } == true

    /* ---------- أرشيف الشهور ---------- */

    private fun snapshotMonth(month: String, text: String) {
        if (month.isBlank() || text.isBlank()) return
        val map = loadMonths(store.months)
        map[month] = text
        if (map.size > 24) {
            val keep = map.keys.sortedByDescending { monthKey(it) }.take(24)
            val trimmed = LinkedHashMap<String, String>()
            for (k in keep) map[k]?.let { trimmed[k] = it }
            store.months = encodeMonths(trimmed)
        } else {
            store.months = encodeMonths(map)
        }
    }

    fun archivedMonths(): List<String> {
        val cur = payload?.data?.month.orEmpty()
        return loadMonths(store.months).keys
            .filter { it.isNotBlank() && monthKey(it) > 0 && it != cur }
            .sortedByDescending { monthKey(it) }
    }

    fun archivePayload(): Payload? {
        val t = loadMonths(store.months)[archiveMonth] ?: return null
        val o = jo(t) ?: return null
        return parsePayload(o)
    }

    fun saveProfile(fn: String, ln: String, ph: String, show: Boolean) {
        firstName = fn.trim().ifBlank { "زياد" }
        familyName = ln.trim()
        phone = ph.trim()
        showPhone = show
        store.firstName = firstName
        store.familyName = familyName
        store.phone = phone
        store.showPhone = show
    }

    fun updateAvatar(path: String) {
        avatar = path
        store.avatar = path
    }

    fun clearAvatar() {
        val old = avatar
        avatar = ""
        store.avatar = ""
        if (old.isNotBlank()) {
            try {
                java.io.File(old).delete()
            } catch (e: Exception) {
            }
        }
    }

    /** ساعات شهر مؤرشف من النسخة المحفوظة على الموبايل */
    fun archivedHours(month: String): String {
        val t = loadMonths(store.months)[month] ?: return ""
        val o = jo(t) ?: return ""
        val d = o.optJSONObject("data") ?: return ""
        return d.optString("hours").orEmpty()
    }

    /** تحية صغيرة في البار، باسمه الأول بس */
    fun greeting(): String {
        val n = firstName.trim()
        if (n.isBlank()) return L("أهلاً بيك", "Welcome back")
        return if (Lang.en) "Hi, $n" else "أهلاً بيك، $n"
    }

    fun fullName(): String = (firstName.trim() + " " + familyName.trim()).trim()

    /* ---------- الإيرادات ---------- */

    fun openRevenue() {
        goScreen("revenue")
        refreshRevenue()
    }

    fun refreshRevenue(month: String = "") {
        if (url.isBlank() || revenueBusy) return
        revenueBusy = true
        scope.launch {
            val m = month.ifBlank { payload?.data?.month.orEmpty() }
            val q = "action=revenue" + (if (m.isBlank()) "" else "&month=" + java.net.URLEncoder.encode(m, "UTF-8"))
            val text = withContext(Dispatchers.IO) { Api.getJson(url, q) }
            val o = text?.let { jo(it) }
            if (o != null && o.optBoolean("ok", false)) revenue = parseRevenue(o)
            revenueBusy = false
        }
    }

    fun openRevenueDay(date: String, label: String) {
        revenueDate = date
        revenueLabel = label
        revNote = ""
        revDayConfirm = false
        val day = revenue?.days?.firstOrNull { it.date == date }
        revEdits = if (day == null || day.items.isEmpty()) {
            listOf(RevEdit(0, "", ""))
        } else {
            day.items.map { RevEdit(it.row, it.branch, trimNum(it.amount)) }
        }
    }

    fun addRevRow() {
        if (revEdits.size >= 6) return
        revEdits = revEdits + RevEdit(0, "", "")
    }

    fun removeRevRow(index: Int) {
        if (index < 0 || index >= revEdits.size) return
        revEdits = revEdits.filterIndexed { i, _ -> i != index }
        if (revEdits.isEmpty()) revEdits = listOf(RevEdit(0, "", ""))
    }

    fun updateRev(index: Int, branch: String? = null, amount: String? = null) {
        revEdits = revEdits.mapIndexed { i, e ->
            if (i != index) e else RevEdit(
                e.row,
                branch ?: e.branch,
                amount ?: e.amount
            )
        }
    }

    /** بيسجل الإيرادات: بيضيف الجديد، بيعدّل اللي اتغيّر، وبيمسح اللي اتشال */
    fun saveRevenue() {
        if (url.isBlank()) {
            toast(L("مش مربوط بالبيانات", "Not connected to the data"))
            return
        }
        if (revBusy) return
        val date = revenueDate
        if (date.isBlank()) return
        val old = revenue?.days?.firstOrNull { it.date == date }?.items ?: emptyList()
        val rowsLeft = revEdits.mapNotNull { if (it.row > 0) it.row else null }.toSet()
        val toDelete = old.map { it.row }.filter { it !in rowsLeft }

        val toAdd = ArrayList<Pair<String, Double>>()
        val toSet = ArrayList<Triple<Int, String, Double>>()
        for (e in revEdits) {
            val amount = parseNum(e.amount)
            val branch = e.branch.trim()
            if (branch.isBlank() && (e.amount.isBlank())) continue
            if (branch.isBlank()) {
                revNote = L("اختار الفرع لكل مبلغ", "Pick a branch for every amount")
                return
            }
            if (amount == null || amount <= 0.0) {
                revNote = L("المبلغ لازم يكون رقم أكبر من صفر", "The amount must be a number above zero")
                return
            }
            if (e.row > 0) {
                val before = old.firstOrNull { it.row == e.row }
                if (before == null || before.branch != branch || Math.abs(before.amount - amount) > 0.001) {
                    toSet.add(Triple(e.row, branch, amount))
                }
            } else {
                toAdd.add(branch to amount)
            }
        }
        if (toAdd.isEmpty() && toSet.isEmpty() && toDelete.isEmpty()) {
            revNote = L("مفيش تغيير", "Nothing changed")
            return
        }

        revBusy = true
        revNote = ""
        scope.launch {
            var failed = ""
            for (row in toDelete) {
                val o = postSync(JSONObject().put("action", "delRevenue").put("row", row))
                if (o == null || !o.optBoolean("ok", false)) { failed = errOf(o, L("مش قادر يمسح", "Could not delete")); break }
            }
            if (failed.isBlank()) for (t in toSet) {
                val o = postSync(JSONObject().put("action", "setRevenue").put("row", t.first).put("branch", t.second).put("amount", t.third))
                if (o == null || !o.optBoolean("ok", false)) { failed = errOf(o, L("مش قادر يعدّل", "Could not update")); break }
            }
            if (failed.isBlank()) for (a in toAdd) {
                val o = postSync(JSONObject().put("action", "addRevenue").put("date", date).put("branch", a.first).put("amount", a.second))
                if (o == null || !o.optBoolean("ok", false)) { failed = errOf(o, L("مش قادر يسجل", "Could not save")); break }
            }
            revBusy = false
            if (failed.isNotBlank()) {
                revNote = failed
                toast(failed)
                return@launch
            }
            closeSheet()
            toast(L("اتسجلت الإيرادات", "Revenue saved"))
            refreshRevenue()
        }
    }

    /** مسح كل إيراد يوم واحد: بيمسح من أخر صف لأول صف عشان أرقام الصفوف تفضل صح */
    fun deleteRevenueDay() {
        if (url.isBlank() || revBusy) return
        val date = revenueDate
        if (date.isBlank()) return
        val rows = revenue?.days?.firstOrNull { it.date == date }?.items
            ?.map { it.row }?.filter { it > 0 }?.sortedDescending().orEmpty()
        if (rows.isEmpty()) {
            toast(L("مفيش إيراد مسجل في اليوم ده", "No revenue logged for this day"))
            return
        }
        revBusy = true
        revNote = ""
        scope.launch {
            var failed = ""
            for (row in rows) {
                val o = postSync(JSONObject().put("action", "delRevenue").put("row", row))
                if (o == null || !o.optBoolean("ok", false)) {
                    failed = errOf(o, L("مش قادر يمسح", "Could not delete"))
                    break
                }
            }
            revBusy = false
            if (failed.isNotBlank()) {
                revNote = failed
                toast(failed)
                return@launch
            }
            revDayConfirm = false
            closeSheet()
            toast(L("اتمسح إيراد اليوم", "The day's revenue was deleted"))
            refreshRevenue()
        }
    }

    private suspend fun postSync(body: JSONObject): JSONObject? {
        if (url.isBlank()) return null
        val res = withContext(Dispatchers.IO) { Api.post(url, body.toString()) }
        return res.body?.let { jo(it) }
    }

    private fun errOf(o: JSONObject?, fallback: String): String {
        val e = o?.optString("error").orEmpty()
        return if (e.isBlank()) fallback else e
    }

    fun openMonthsLibrary() {
        openSheet("months")
        loadMonths()
    }

    fun loadMonths() {
        if (url.isBlank() || monthsBusy) return
        monthsBusy = true
        scope.launch {
            val text = withContext(Dispatchers.IO) { Api.getJson(url, "action=months") }
            val o = text?.let { jo(it) }
            if (o != null && o.optBoolean("ok", false)) months = parseMonths(o)
            monthsBusy = false
        }
    }

    private suspend fun fetchMonthView(month: String): MonthView? {
        if (url.isBlank() || month.isBlank()) return null
        val q = "action=monthData&month=" + java.net.URLEncoder.encode(month, "UTF-8")
        val text = withContext(Dispatchers.IO) { Api.getJson(url, q) }
        val o = text?.let { jo(it) } ?: return null
        if (!o.optBoolean("ok", false)) return null
        return parseMonthView(o)
    }

    fun openMonth(month: String) {
        viewMonth = month
        monthView = null
        goScreen("month")
        refreshMonth()
    }

    fun refreshMonth() {
        val m = viewMonth
        if (m.isBlank() || monthBusy) return
        monthBusy = true
        scope.launch {
            val mv = fetchMonthView(m)
            if (mv != null) monthView = mv
            monthBusy = false
        }
    }

    /**
     * شهر من الأرشيف بيفتح بالبيانات الحية من الشيت (monthData) مش من لقطة قديمة،
     * عشان الأرقام تبقى مطابقة للي في الورقة.
     */
    fun openArchiveMonth(m: String) {
        archiveMonth = m
        viewMonth = m
        monthView = null
        goScreen("month")
        refreshMonth()
    }

    fun toast(msg: String) {
        toastMsg = msg
        toastId += 1
    }

    fun clearToast() {
        toastMsg = ""
    }

    fun toggleTheme() {
        theme = if (theme == "dark") "light" else "dark"
        store.theme = theme
    }

    fun toggleLang() {
        lang = if (lang == "en") "ar" else "en"
        store.lang = lang
        Lang.en = lang == "en"
        load()
    }

    fun applyAccent(a: Accent) {
        accent = a
        store.accent = a.h.toString() + "," + a.s.toString() + "," + a.l.toString()
    }

    /**
     * شيفت امبارح بيتقرا من تاب الشهر الحالي، فأول يوم في الشهر (بعد 12 بالليل)
     * بيدوّر على يوم 31 في تاب الشهر الجديد ومش بيلاقيه، فالحضور والانصراف بيطلعوا فاضيين.
     * هنا بنجيب الشهر اللي فات من نفس الرابط ونكمّل بيانات امبارح منه.
     */
    private suspend fun fixYesterdayShift(o: JSONObject): JSONObject {
        try {
            val d = o.optJSONObject("data") ?: return o
            val sh = d.optJSONObject("shift") ?: return o
            val yDate = sh.optString("yesterday").orEmpty().trim()
            val cur = d.optString("month").orEmpty().trim()
            if (yDate.isBlank() || cur.isBlank() || url.isBlank()) return o
            val ym = monthOfISO(yDate)
            if (ym.isBlank() || ym == cur) return o
            val q = "action=monthData&month=" + java.net.URLEncoder.encode(ym, "UTF-8")
            val t = withContext(Dispatchers.IO) { Api.getJson(url, q) } ?: return o
            val mv = jo(t) ?: return o
            if (!mv.optBoolean("ok", false)) return o
            val days = mv.optJSONArray("days") ?: return o
            var inT = ""
            var out = ""
            var found = false
            for (i in 0 until days.length()) {
                val day = days.optJSONObject(i) ?: continue
                if (jstr(day, "date") == yDate) {
                    inT = jstr(day, "in")
                    out = jstr(day, "out")
                    found = true
                    break
                }
            }
            if (!found) return o
            sh.put("yIn", inT)
            sh.put("yOut", out)
            sh.put("openYesterday", inT.isNotBlank() && out.isBlank())
        } catch (e: Exception) {
        }
        return o
    }

    fun saveUrl(v: String) {
        url = v.trim()
        store.url = url
    }

    fun clearUrl() {
        saveUrl("")
        store.cache = null
        payload = null
        setupErr = ""
        resetTo("setup")
    }

    fun load() {
        if (url.isBlank()) {
            resetTo("setup")
            return
        }
        loading = true
        scope.launch {
            val text = withContext(Dispatchers.IO) { Api.getJson(url, "lang=" + lang) }
            val first = text?.let { jo(it) }
            loading = false
            if (first != null && first.optBoolean("ok", false)) {
                /* أول يوم في الشهر بعد 12 بالليل: شيفت امبارح في تاب الشهر اللي فات */
                val o = fixYesterdayShift(first)
                val fresh = parsePayload(o)
                payload = fresh
                offline = false
                store.cache = o.toString()
                Reminders.ensureChannel(ctx)
                Reminders.scheduleAll(ctx, fresh.tasks)
                Reminders.scheduleCheckout(ctx, fresh)
                snapshotMonth(fresh.data.month, text)
                refreshRevenue(fresh.data.month)
                flushQueue()
            } else {
                val c = store.cache
                if (c != null) {
                    val co = jo(c)
                    if (co != null) {
                        val cp = parsePayload(co)
                        if (cp.ok) {
                            payload = cp
                            offline = true
                        }
                    }
                }
                if (payload == null) {
                    resetTo("setup")
                    val err = first?.optString("error").orEmpty()
                    setupErr = if (err.isBlank()) {
                        L(
                            "مش قادر أوصل للبيانات. اتأكد إن النت شغال وإن الرابط صح.",
                            "Cannot reach the data. Check the internet and the link."
                        )
                    } else err
                }
            }
        }
    }

    /** قراءة فورية من الشيت من غير ما نلمس حالة التحميل */
    private suspend fun fetchNow(): Payload? {
        if (url.isBlank()) return null
        val text = withContext(Dispatchers.IO) { Api.getJson(url, "lang=" + lang) }
        val o = text?.let { jo(it) } ?: return null
        if (!o.optBoolean("ok", false)) return null
        val fresh = parsePayload(o)
        payload = fresh
        offline = false
        store.cache = text
        snapshotMonth(fresh.data.month, text)
        return fresh
    }

    fun flushQueue() {
        if (flushing || queue.isEmpty() || url.isBlank()) return
        flushing = true
        scope.launch {
            var any = false
            for (q in queue.toList()) {
                val body = JSONObject()
                    .put("action", "addTask")
                    .put("task", q.task)
                    .put("date", q.date)
                    .put("time", q.time)
                val res = withContext(Dispatchers.IO) { Api.post(url, body.toString()) }
                val o = res.body?.let { jo(it) }
                if (o != null && o.optBoolean("ok", false)) {
                    queue = queue.filter { it.uid != q.uid }
                    any = true
                }
            }
            store.queue = encodeQueue(queue)
            flushing = false
            if (any) load()
        }
    }

    fun addTask(text: String, date: String, time: String) {
        val item = PendingTask("q" + System.currentTimeMillis().toString(), text, date, time)
        queue = queue + item
        store.queue = encodeQueue(queue)
        closeSheet()
        toast(L("بيتسجل...", "Saving..."))
        flushQueue()
    }

    fun post(body: JSONObject, done: (JSONObject?) -> Unit = {}) {
        if (url.isBlank()) {
            lastError = L("محتاج نت عشان يتسجل", "Needs internet to save")
            toast(lastError)
            done(null)
            return
        }
        lastError = ""
        scope.launch {
            val res = withContext(Dispatchers.IO) { Api.post(url, body.toString()) }
            val o = res.body?.let { jo(it) }
            lastError = when {
                o != null -> ""
                res.error != null -> L("مش قادر أوصل للسيرفر (", "Cannot reach the server (") + res.error + ")"
                else -> L("رد غير متوقع من السيرفر (HTTP ", "Unexpected answer from the server (HTTP ") + res.code + ")"
            }
            done(o)
            load()
        }
    }

    /** مقارنة اللي في الشيت باللي إحنا بعتناه — نفس منطق صفحة الويب */
    private fun sameText(kind: String, live: String?, want: String?): Boolean {
        val a = parseT(live) ?: return false
        val b = parseT(want) ?: return false
        val ap = if (a.p.isBlank()) inferP(kind) else a.p
        return a.h == b.h && a.m == b.m && ap == b.p
    }

    fun tickTask(t: TaskItem) {
        val want = !t.done
        val pl = payload
        if (pl != null) {
            payload = pl.copy(
                tasks = pl.tasks.map {
                    if (it.row == t.row && it.task == t.task) {
                        it.copy(done = want, doneDate = if (want) todayISO() else "")
                    } else it
                }
            )
        }
        toast(if (want) L("خلصت ✓", "Done ✓") else L("رجعت زي ما كانت", "Back as it was"))
        val body = JSONObject()
            .put("action", "setTaskDone")
            .put("row", t.row)
            .put("task", t.task)
            .put("date", t.date)
            .put("time", t.time)
            .put("done", want)
        post(body) { o ->
            if (o == null || !o.optBoolean("ok", false)) {
                val err = o?.optString("error").orEmpty()
                toast(
                    if (err.isBlank()) L("محتاج نت عشان تتسجل", "Needs internet to save") else err
                )
            }
        }
    }

    fun toggleTodayVacation() {
        val v = shiftView()
        val date = v.date.ifBlank { todayISO() }
        val want = !isVacation(date)
        if (want && (v.inT.isNotBlank() || v.out.isNotBlank())) {
            toast(
                L(
                    "النهارده فيه تسجيل — امسحه الأول لو اليوم اجازة",
                    "Today already has a log — clear it first if it is a vacation"
                )
            )
            return
        }
        toast(if (want) L("بيسجل اجازة...", "Marking vacation...") else L("بيشيل الاجازة...", "Removing vacation..."))
        val body = JSONObject()
            .put("action", "setVacation")
            .put("date", date)
            .put("on", want)
            .put("force", false)
        post(body) { o ->
            if (o != null && o.optBoolean("ok", false)) {
                toast(if (want) L("النهارده اجازة", "Today is a vacation") else L("اتشالت الاجازة", "Vacation removed"))
            } else if (o != null) {
                val m = o.optString("message").orEmpty().ifBlank { o.optString("error").orEmpty() }
                toast(
                    if (m.isBlank()) L("مش قادر أسجلها — يمكن فيه تسجيل شغل في اليوم ده", "Could not save it — this day may already have a work log") else m
                )
            }
        }
    }

    fun applyDay() {
        val want = dayTarget.on
        val date = dayTarget.date
        val label = dayTarget.label
        closeSheet()
        toast(L("بيسجل...", "Saving..."))
        val body = JSONObject()
            .put("action", "setVacation")
            .put("date", date)
            .put("on", want)
            .put("force", false)
        post(body) { o ->
            if (o != null && o.optBoolean("ok", false)) {
                toast(if (want) L("اتسجلت اجازة ", "Marked vacation ") + label else L("اتشالت اجازة ", "Vacation removed ") + label)
            } else if (o != null) {
                val m = o.optString("message").orEmpty().ifBlank { o.optString("error").orEmpty() }
                toast(if (m.isBlank()) L("مش قادر أتأكد إنه اتسجل — افتح الشيت وشوف", "Could not confirm it saved — open the sheet and check") else m)
            }
        }
    }

    fun openShift(editDate: String?, label: String?, miss: Boolean = false) {
        val s = payload?.data?.shift ?: ShiftInfo()
        val cal = Calendar.getInstance()
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val nowP = if (hour24 < 12) "ص" else "م"
        val nowH = ((hour24 + 11) % 12) + 1
        val nowM = cal.get(Calendar.MINUTE)

        val editing = editDate != null
        var date: String
        var inVal = ""
        var outVal = ""
        var useY = false

        if (editing) {
            date = editDate ?: todayISO()
            val d = payload?.data?.days?.firstOrNull { it.date == date }
                ?: monthView?.days?.firstOrNull { it.date == date }
            if (d != null) {
                inVal = d.inT
                outVal = d.out
            }
        } else {
            val v = shiftView()
            useY = v.useY
            date = v.date.ifBlank { todayISO() }
            inVal = v.inT
            outVal = v.out
        }

        val pi = parseT(inVal)
        val po = parseT(outVal)
        val inP = pi?.p?.ifBlank { inferP("in") } ?: inferP("in")
        val outP = po?.p?.ifBlank { inferP("out") } ?: inferP("out")

        var inOn: Boolean
        var outOn: Boolean
        if (editing) {
            inOn = true
            outOn = true
        } else if (inVal.isBlank() && outVal.isBlank()) {
            inOn = true
            outOn = false
        } else if (inVal.isNotBlank() && outVal.isBlank()) {
            inOn = false
            outOn = true
        } else {
            inOn = false
            outOn = false
        }

        // يوم فات: الحضور والانصراف الاتنين مفتوحين
        if (miss) {
            inOn = true
            outOn = true
        }

        shiftTarget = ShiftTarget(
            date = date,
            label = label.orEmpty(),
            edit = editing,
            miss = miss,
            useY = useY,
            origIn = inVal,
            origOut = outVal,
            inOn = inOn,
            outOn = outOn,
            inH = pi?.h ?: (if (miss) 5 else nowH),
            inM = pi?.m ?: (if (miss) 0 else nowM),
            inP = if (inVal.isBlank() && miss) "م" else inP,
            outH = po?.h ?: (if (miss) 1 else nowH),
            outM = po?.m ?: (if (miss) 0 else nowM),
            outP = if (outVal.isBlank() && miss) "ص" else outP
        )
        openSheet("shift")
    }

    fun saveShift(
        inOn: Boolean,
        outOn: Boolean,
        inH: Int,
        inM: Int,
        inP: String,
        outH: Int,
        outM: Int,
        outP: String
    ) {
        val t = shiftTarget
        val body = JSONObject()
            .put("action", "saveShift")
            .put("date", t.date)
            .put("force", true)
        var wantIn = false
        var wantOut = false
        if (inOn && !sameAs("in", t.origIn, inH, inM, inP)) {
            body.put("in", to24(inH, inM, inP))
            body.put("inP", inP)
            wantIn = true
        }
        if (outOn && !sameAs("out", t.origOut, outH, outM, outP)) {
            body.put("out", to24(outH, outM, outP))
            body.put("outP", outP)
            wantOut = true
        }
        if (!wantIn && !wantOut) {
            toast(L("مفيش تغيير", "Nothing changed"))
            return
        }
        closeSheet()
        toast(L("بيسجل...", "Saving..."))
        val wantInText = if (wantIn) inH.toString() + ":" + pad2(inM) + ampmMark(inP) else ""
        val wantOutText = if (wantOut) outH.toString() + ":" + pad2(outM) + ampmMark(outP) else ""
        post(body) { o ->
            if (o == null) {
                toast(lastError.ifBlank { L("محتاج نت عشان يتسجل الوقت", "Needs internet to save the time") })
            } else if (o.optBoolean("ok", false)) {
                toast(L("بيسجل...", "Saving..."))
                scope.launch {
                    var landed = false
                    var lastIn = ""
                    var lastOut = ""
                    val targetMonth = monthOfDate(t.date)
                    val inCurrent = targetMonth.isNotBlank() && targetMonth == payload?.data?.month
                    for (attempt in 0 until 7) {
                        delay(if (attempt == 0) 900L else 1300L)
                        if (inCurrent) {
                            val p2 = fetchNow() ?: continue
                            val sh = p2.data.shift
                            lastIn = if (t.useY) sh.yIn else sh.inT
                            lastOut = if (t.useY) sh.yOut else sh.out
                        } else {
                            val mv = fetchMonthView(targetMonth) ?: continue
                            monthView = mv
                            val row = mv.days.firstOrNull { it.date == t.date }
                            lastIn = row?.inT ?: ""
                            lastOut = row?.out ?: ""
                        }
                        val okIn = !wantIn || sameText("in", lastIn, wantInText)
                        val okOut = !wantOut || sameText("out", lastOut, wantOutText)
                        if (okIn && okOut) {
                            landed = true
                            break
                        }
                    }
                    if (landed && !inCurrent) refreshMonth()
                    if (landed) {
                        toast(
                            when {
                                wantIn && wantOut -> L("اتسجل الحضور والانصراف", "Check-in and check-out saved")
                                wantIn -> L("اتسجل الحضور ", "Checked in ") + wantInText
                                else -> L("اتسجل الانصراف ", "Checked out ") + wantOutText
                            }
                        )
                    } else {
                        val applied = o.optJSONObject("applied")?.toString().orEmpty()
                        val srvDate = o.optString("date").orEmpty()
                        val detail = (if (srvDate.isBlank()) "" else shortDate(srvDate) + " ") + applied
                        toast(
                            L("الشيت لسه بيوري ", "The sheet still shows ") +
                                (if (lastIn.isBlank() && lastOut.isBlank()) "—" else (lastIn.ifBlank { "—" } + " / " + lastOut.ifBlank { "—" })) +
                                L(" — والسيرفر قال: ", " — server said: ") + detail.ifBlank { "-" }
                        )
                    }
                }
            } else {
                val err = o.optString("error").orEmpty().ifBlank { o.optString("message").orEmpty() }
                toast(if (err.isBlank()) L("مش قادر أتأكد إنه اتسجل — افتح الشيت وشوف", "Could not confirm it saved — open the sheet and check") else err)
            }
        }
    }

    fun clearDay() {
        val date = shiftTarget.date
        if (date.isBlank()) return
        closeSheet()
        toast(L("بيمسح...", "Deleting..."))
        val body = JSONObject()
            .put("action", "saveShift")
            .put("date", date)
            .put("clear", true)
            .put("force", true)
        post(body) { o ->
            if (o == null) {
                toast(L("محتاج نت عشان يتمسح", "Needs internet to delete"))
            } else if (o.optBoolean("ok", false)) {
                toast(L("اتمسح من السجل", "Removed from the log"))
                if (monthOfDate(date) == viewMonth) refreshMonth()
            } else {
                val err = o.optString("error").orEmpty()
                toast(if (err.isBlank()) L("مش قادر أتأكد — افتح الشيت وشوف", "Could not confirm — open the sheet and check") else err)
            }
        }
    }

    /** بيجيب ملف الشهر من السيرفر. بيرجّع (البايتس، اسم الملف) أو null. */
    private suspend fun fetchPdf(month: String): Pair<ByteArray, String>? {
        val q = "action=monthPdf&month=" + java.net.URLEncoder.encode(month, "UTF-8") + "&lang=" + lang
        val text = withContext(Dispatchers.IO) { Api.getJson(url, q) }
        val o = text?.let { jo(it) } ?: return null
        if (!o.optBoolean("ok", false)) {
            val err = o.optString("error").orEmpty()
            if (err.isNotBlank()) lastError = err
            return null
        }
        val b64 = o.optString("b64").orEmpty()
        if (b64.isBlank()) return null
        val bytes = withContext(Dispatchers.IO) {
            try {
                android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
            } catch (e: Exception) {
                null
            }
        } ?: return null
        val name = o.optString("filename").orEmpty()
            .ifBlank { "saati-" + month.replace("/", "-") + ".pdf" }
        return bytes to name
    }

    /** تنزيل: بيحفظ في التنزيلات وبعدين بيفتحه لوحده. */
    fun downloadPdf(month: String) {
        if (month.isBlank()) {
            toast(L("مفيش بيانات", "No data yet"))
            return
        }
        if (url.isBlank()) {
            toast(L("مش مربوط بالبيانات", "Not connected to the data"))
            return
        }
        if (busy == "pdf") return
        busy = "pdf"
        toast(L("بجهّز الـ PDF...", "Preparing the PDF..."))
        scope.launch {
            val got = fetchPdf(month)
            if (got == null) {
                busy = ""
                val err = lastError
                lastError = ""
                toast(
                    if (err.isNotBlank()) err
                    else L("مش قادر أطلع الـ PDF", "Could not build the PDF")
                )
                return@launch
            }
            val (bytes, name) = got
            val saved = withContext(Dispatchers.IO) { PdfSaver.save(ctx, bytes, name) }
            busy = ""
            if (saved == null) {
                toast(L("مش قادر أحفظ الـ PDF", "Could not save the PDF"))
                return@launch
            }
            toast(L("نزل الـ PDF: ", "PDF downloaded: ") + saved.shown)
            val opened = PdfShare.open(ctx, saved)
            if (!opened) {
                toast(
                    L(
                        "الملف اتحفظ في التنزيلات، ومفيش تطبيق على الموبايل يفتح PDF.",
                        "The file is saved in Downloads, but no PDF app on the phone can open it."
                    )
                )
            }
        }
    }

    /** مشاركة: من غير تنزيل، نسخة في الكاش وبعدين قائمة المشاركة. */
    fun sharePdf(month: String) {
        if (month.isBlank()) {
            toast(L("مفيش بيانات", "No data yet"))
            return
        }
        if (url.isBlank()) {
            toast(L("مش مربوط بالبيانات", "Not connected to the data"))
            return
        }
        if (busy == "pdf") return
        busy = "pdf"
        toast(L("بجهّز الملف للمشاركة...", "Preparing the file to share..."))
        scope.launch {
            val got = fetchPdf(month)
            if (got == null) {
                busy = ""
                val err = lastError
                lastError = ""
                toast(
                    if (err.isNotBlank()) err
                    else L("مش قادر أطلع الـ PDF", "Could not build the PDF")
                )
                return@launch
            }
            val (bytes, name) = got
            val cached = withContext(Dispatchers.IO) { PdfShare.cache(ctx, bytes, name) }
            busy = ""
            if (cached == null) {
                toast(L("مش قادر أجهّز الملف", "Could not prepare the file"))
                return@launch
            }
            if (!PdfShare.share(ctx, cached)) {
                toast(L("مفيش تطبيق للمشاركة على الموبايل", "No app on the phone can share it"))
            }
        }
    }
}

/** اليوم ما بيقفلش 12 بالليل — الشيفت بيفضل مفتوح لحد 2 الصبح */
fun useYesterdayShift(hour24: Int): Boolean = hour24 in 0..1

/** "2026-12-24" -> "12/2026" */
fun monthOfDate(date: String): String {
    val m = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").find(date.trim()) ?: return ""
    val y = m.groupValues[1]
    val mo = m.groupValues[2].toIntOrNull() ?: return ""
    return mo.toString() + "/" + y
}

/** "HH:MM" -> دقايق من أول اليوم */
fun minutesOf(hhmm: String): Int? {
    val m = Regex("^(\\d{2}):(\\d{2})$").find(hhmm.trim()) ?: return null
    val h = m.groupValues[1].toIntOrNull() ?: return null
    val mm = m.groupValues[2].toIntOrNull() ?: return null
    return h * 60 + mm
}

fun pad2(n: Int): String = if (n < 10) "0" + n.toString() else n.toString()

/** "2026-12-31" -> "12/2026" */
fun monthOfISO(date: String): String {
    val p = date.trim().split("-")
    if (p.size != 3) return ""
    val y = p[0].toIntOrNull() ?: return ""
    val m = p[1].toIntOrNull() ?: return ""
    if (m < 1 || m > 12) return ""
    return m.toString() + "/" + y
}

fun todayISO(): String {
    val c = Calendar.getInstance()
    return c.get(Calendar.YEAR).toString() + "-" + pad2(c.get(Calendar.MONTH) + 1) + "-" + pad2(c.get(Calendar.DAY_OF_MONTH))
}

data class T12(val h: Int, val m: Int, val p: String)

fun parseT(v: String?): T12? {
    var s = (v ?: "").trim()
    if (s.isEmpty()) return null
    var p = ""
    val last = s[s.length - 1]
    if (last == 'ص' || last == 'م') {
        p = last.toString()
        s = s.substring(0, s.length - 1).trim()
    }
    val m = Regex("^(\\d{1,2}):(\\d{2})$").find(s) ?: return null
    val h = m.groupValues[1].toIntOrNull() ?: return null
    val mm = m.groupValues[2].toIntOrNull() ?: return null
    if (h > 23 || mm > 59) return null
    return T12(((h + 11) % 12) + 1, mm, p)
}

fun inferP(kind: String): String = if (kind == "in") "م" else "ص"

fun ampmMark(p: String): String = if (Lang.en) (if (p == "ص") " AM" else " PM") else p

fun sameAs(kind: String, orig: String?, h12: Int, m: Int, p: String): Boolean {
    val t = parseT(orig) ?: return false
    val op = if (t.p.isBlank()) inferP(kind) else t.p
    return t.h == h12 && t.m == m && op == p
}

fun to24(h12: Int, m: Int, p: String): String {
    val h24 = (h12 % 12) + if (p == "م") 12 else 0
    return pad2(h24) + ":" + pad2(m)
}

fun ampmText(v: String): String {
    if (!Lang.en || v.isBlank()) return v
    return v.replace("ص", " AM").replace("م", " PM").replace(Regex("\\s+"), " ").trim()
}

fun cnt(n: Int, ar: String, one: String, many: String): String =
    if (Lang.en) n.toString() + " " + (if (n == 1) one else many) else n.toString() + " " + ar

fun orDash(v: String?): String = if (v.isNullOrBlank()) "-" else v

fun shortDate(s: String?): String {
    val m = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").find(s ?: "") ?: return s ?: ""
    return m.groupValues[3] + "/" + m.groupValues[2]
}

fun monthPrefix(p: Payload?): String {
    val mm = p?.data?.month ?: ""
    val m = Regex("^(\\d{1,2})/(\\d{4})$").find(mm)
    if (m != null) {
        val mo = m.groupValues[1].toIntOrNull() ?: 1
        return m.groupValues[2] + "-" + pad2(mo)
    }
    val c = Calendar.getInstance()
    return c.get(Calendar.YEAR).toString() + "-" + pad2(c.get(Calendar.MONTH) + 1)
}

fun shiftLabel(t: ShiftTarget): String {
    if (t.miss) {
        return L("تسجيل ", "Logging ") + (if (t.label.isBlank()) shortDate(t.date) else t.label) +
            L(" · يوم فات", " · past day")
    }
    if (t.edit) {
        return L("تعديل شيفت ", "Editing shift ") + (if (t.label.isBlank()) shortDate(t.date) else t.label)
    }
    return L("شيفت ", "Shift ") + shortDate(t.date) +
        (if (t.useY) L(" · امبارح", " · yesterday") else L(" · النهارده", " · today"))
}

/** صف في شاشة إيرادات اليوم: row = 0 يعني جديد */
data class RevEdit(val row: Int, val branch: String, val amount: String)

fun trimNum(v: Double): String {
    val r = Math.round(v * 100.0) / 100.0
    return if (Math.abs(r - Math.floor(r)) < 0.001) Math.floor(r).toLong().toString()
    else r.toString()
}
