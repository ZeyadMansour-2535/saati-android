package com.zeyad.saati

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

object Reminders {

    private const val CHANNEL_ID = "saati.tasks"
    private const val PREFS = "saati"
    private const val KEY_IDS = "alarmIds"
    private const val ID_OUT_1 = 9001
    private const val ID_OUT_2 = 9002

    fun ensureChannel(ctx: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_ID,
                        L("تنبيه المهام", "Task reminders"),
                        NotificationManager.IMPORTANCE_HIGH
                    )
                    ch.description = L("تنبيه لكل مهمة ليها وقت", "A reminder for every task with a time")
                    nm.createNotificationChannel(ch)
                }
            }
        } catch (e: Exception) {
        }
    }

    fun canNotify(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun alarmManager(ctx: Context): AlarmManager? =
        try {
            ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        } catch (e: Exception) {
            null
        }

    private fun cancelAll(ctx: Context) {
        val am = alarmManager(ctx) ?: return
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_IDS, "") ?: ""
        if (raw.isNotBlank()) {
            for (part in raw.split(",")) {
                val id = part.trim().toIntOrNull() ?: continue
                try {
                    am.cancel(pending(ctx, id, "", ""))
                } catch (e: Exception) {
                }
            }
        }
        prefs.edit().putString(KEY_IDS, "").apply()
    }

    private fun pending(ctx: Context, id: Int, task: String, whenText: String): PendingIntent =
        pendingFor(ctx, id, "task", task, whenText)

    private fun pendingFor(ctx: Context, id: Int, kind: String, task: String, whenText: String): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java)
        i.putExtra("kind", kind)
        i.putExtra("task", task)
        i.putExtra("when", whenText)
        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags = flags or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(ctx, id, i, flags)
    }

    /** بيعيد جدولة تنبيهات كل المهام اللي ليها وقت في المستقبل. */
    fun scheduleAll(ctx: Context, tasks: List<TaskItem>) {
        try {
            ensureChannel(ctx)
            val am = alarmManager(ctx) ?: return
            cancelAll(ctx)
            val ids = ArrayList<String>()
            for (t in tasks) {
                if (t.done) continue
                if (t.time.isBlank()) continue
                val ms = whenMillis(t.date, t.time) ?: continue
                if (ms <= System.currentTimeMillis() + 5000) continue
                val id = (t.task + "|" + t.date + "|" + t.time).hashCode()
                val pi = pending(ctx, id, t.task, t.date + " · " + t.time)
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
                    } else {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
                    }
                    ids.add(id.toString())
                } catch (e: Exception) {
                    try {
                        am.set(AlarmManager.RTC_WAKEUP, ms, pi)
                        ids.add(id.toString())
                    } catch (e2: Exception) {
                    }
                }
            }
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_IDS, ids.joinToString(",")).apply()
        } catch (e: Exception) {
        }
    }

    private fun whenMillis(date: String, time: String): Long? {
        val d = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").find(date.trim()) ?: return null
        val t = Regex("^(\\d{1,2}):(\\d{2})$").find(time.trim()) ?: return null
        val y = d.groupValues[1].toIntOrNull() ?: return null
        val mo = d.groupValues[2].toIntOrNull() ?: return null
        val day = d.groupValues[3].toIntOrNull() ?: return null
        val h = t.groupValues[1].toIntOrNull() ?: return null
        val mi = t.groupValues[2].toIntOrNull() ?: return null
        val c = Calendar.getInstance()
        c.set(y, mo - 1, day, h, mi, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    /** تنبيهين بس: 1:10 و 1:30 بعد منتصف يوم الشيفت، ولو الانصراف لسه مش مسجل. */
    fun scheduleCheckout(ctx: Context, p: Payload) {
        try {
            ensureChannel(ctx)
            val am = alarmManager(ctx) ?: return
            val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

            for (id in intArrayOf(ID_OUT_1, ID_OUT_2)) {
                try { am.cancel(pendingFor(ctx, id, "checkout", "", "")) } catch (e: Exception) { }
            }

            val s = p.data.shift
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val useY = hour < 2
            val date = if (useY) s.yesterday else s.today
            val inT = if (useY) s.yIn else s.inT
            val out = if (useY) s.yOut else s.out
            if (date.isBlank() || inT.isBlank() || out.isNotBlank()) return

            val base = dayMillis(date) ?: return
            val slots = listOf(
                Pair(ID_OUT_1, base + 70L * 60L * 1000L),
                Pair(ID_OUT_2, base + 90L * 60L * 1000L)
            )
            val ids = ArrayList<String>()
            for (slot in slots) {
                if (slot.second <= System.currentTimeMillis() + 5000) continue
                val pi = pendingFor(ctx, slot.first, "checkout", "", date)
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, slot.second, pi)
                    } else {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, slot.second, pi)
                    }
                    ids.add(slot.first.toString())
                } catch (e: Exception) {
                    try {
                        am.set(AlarmManager.RTC_WAKEUP, slot.second, pi)
                        ids.add(slot.first.toString())
                    } catch (e2: Exception) { }
                }
            }
            val keep = (prefs.getString(KEY_IDS, "") ?: "").split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() && it != ID_OUT_1.toString() && it != ID_OUT_2.toString() }
            prefs.edit().putString(KEY_IDS, (keep + ids).joinToString(",")).apply()
        } catch (e: Exception) {
        }
    }

    /** تنبيه الانصراف: بنتأكد لحظة الإشعار إن الانصراف لسه مش مسجل. */
    fun notifyCheckout(ctx: Context, date: String) {
        try {
            val cache = Store(ctx).cache
            if (cache != null) {
                val o = jo(cache)
                if (o != null) {
                    val s = parsePayload(o).data.shift
                    val out = when (date) {
                        s.today -> s.out
                        s.yesterday -> s.yOut
                        else -> ""
                    }
                    if (out.isNotBlank()) return
                }
            }
            val label = shortDate(date)
            notifyText(
                ctx,
                L("لسه مسجلتش انصراف شيفت ", "No check-out yet for the ") + label,
                L("افتح التطبيق وسجّل الانصراف عشان ساعاتك تتحسب صح.", "Open the app and record it so your hours count.")
            )
        } catch (e: Exception) {
        }
    }

    private fun dayMillis(date: String): Long? {
        val d = Regex("^(\d{4})-(\d{2})-(\d{2})$").find(date.trim()) ?: return null
        val y = d.groupValues[1].toIntOrNull() ?: return null
        val mo = d.groupValues[2].toIntOrNull() ?: return null
        val day = d.groupValues[3].toIntOrNull() ?: return null
        val c = Calendar.getInstance()
        c.set(y, mo - 1, day, 0, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun notifyTask(ctx: Context, task: String, whenText: String) {
        notifyText(ctx, task.ifBlank { L("مهمة", "Task") }, whenText)
    }

    private fun notifyText(ctx: Context, title: String, body: String) {
        try {
            ensureChannel(ctx)
            if (!canNotify(ctx)) return
            val open = Intent(ctx, MainActivity::class.java)
            open.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            var oflags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) oflags = oflags or PendingIntent.FLAG_IMMUTABLE
            val pi = PendingIntent.getActivity(ctx, 1, open, oflags)
            val n = NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_saati)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .build()
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify((title + body).hashCode(), n)
        } catch (e: Exception) {
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val kind = intent.getStringExtra("kind").orEmpty()
        val task = intent.getStringExtra("task").orEmpty()
        val whenText = intent.getStringExtra("when").orEmpty()
        if (kind == "checkout") {
            Reminders.notifyCheckout(ctx, whenText)
        } else {
            Reminders.notifyTask(ctx, task, whenText)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        try {
            val cache = Store(ctx).cache ?: return
            val o = jo(cache) ?: return
            val p = parsePayload(o)
            if (p.ok) Reminders.scheduleAll(ctx, p.tasks)
        } catch (e: Exception) {
        }
    }
}
