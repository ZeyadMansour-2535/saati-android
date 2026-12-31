package com.zeyad.saati.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.RevDay
import com.zeyad.saati.moneyText
import com.zeyad.saati.orDash

/** أزرار الإيرادات في البارات — نفس شكل مكتبة الشهور */
@Composable
fun RevBtn(onClick: () -> Unit) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, pal.line2, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Canvas(Modifier.size(12.dp)) {
            val r = size.minDimension * 0.42f
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawCircle(color = pal.ink2, radius = r, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6f))
            drawLine(pal.ink2, Offset(cx, cy - r * 0.55f), Offset(cx, cy + r * 0.55f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        }
        Text(
            L("الإيرادات", "Revenue"),
            color = pal.ink2,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun RevenueScreen(app: AppState) {
    val pal = LocalPal.current
    val r = app.revenue
    val month = r?.month ?: app.payload?.data?.month.orEmpty()

    Column(Modifier.fillMaxSize()) {
        AppBar(
            title = L("الإيرادات", "Revenue"),
            onBack = { app.screen = "main" },
            actions = { Pill(orDash(month)) }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (r == null) {
                if (app.revenueBusy) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 30.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = pal.a1, modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                    }
                } else {
                    NoteText(L("مش قادر أجيب الإيرادات.", "Could not load the revenue."))
                    GhostButton(L("جرّب تاني", "Try again"), Modifier.fillMaxWidth()) { app.refreshRevenue() }
                }
            } else {
                CardBox {
                    Eyebrow(L("إجمالي الشهر", "Month total"), pal.a1)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            app.show(moneyText(r.total)),
                            color = pal.ink,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            L("ج.م", "EGP"),
                            color = pal.ink2,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    if (r.branches.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        val top = r.branches.maxOf { it.total }.coerceAtLeast(1.0)
                        for (b in r.branches) BranchRow(b.name, b.total, b.total / top)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatMini(L("متوسط الشفت", "Avg shift"), app.show(moneyText(r.avg)), Modifier.weight(1f))
                        StatMini(
                            L("أفضل يوم", "Best day"),
                            if (r.bestLabel.isBlank()) "—" else r.bestLabel + " · " + app.show(moneyText(r.bestTotal)),
                            Modifier.weight(1f)
                        )
                    }
                }

                if (r.days.isEmpty()) {
                    EmptyBox(
                        L(
                            "مفيش إيرادات مسجلة الشهر ده. دوس على أي يوم تحت وسجّل اللي عملته.",
                            "No revenue logged this month. Tap a day below to record what you made."
                        )
                    )
                }
                val allDays = monthDays(month)
                for (d in allDays) {
                    val day = r.days.firstOrNull { it.date == d }
                    RevDayRow(app, d, day)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun BranchRow(name: String, total: Double, fraction: Double) {
    val pal = LocalPal.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Text(name, color = pal.ink2, fontSize = 12.5.sp, modifier = Modifier.width(96.dp))
        Box(
            Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(pal.track)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.toFloat().coerceIn(0.02f, 1f))
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            moneyText(total),
            color = pal.ink,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun StatMini(label: String, value: String, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(pal.soft)
            .border(1.dp, pal.hair, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Text(label, color = pal.ink3, fontSize = 10.sp)
        Text(value, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun RevDayRow(app: AppState, date: String, day: RevDay?) {
    val pal = LocalPal.current
    val label = shortLabel(date)
    val total = day?.total ?: 0.0
    val parts = day?.items?.joinToString(" · ") { it.branch + " " + app.show(moneyText(it.amount)) }.orEmpty()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(16.dp))
            .clickable { app.openRevenueDay(date, label); app.sheet = "revenueDay" }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(10.dp))
        Text(
            if (parts.isBlank()) L("مفيش تسجيل", "Nothing logged") else parts,
            color = if (parts.isBlank()) pal.ph else pal.ink2,
            fontSize = 11.5.sp,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Start
        )
        Text(
            if (total <= 0.0) "—" else app.show(moneyText(total)),
            color = if (total <= 0.0) pal.ph else pal.a1,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/** كل أيام الشهر من 1 لآخره، الأحدث الأول */
private fun monthDays(month: String): List<String> {
    val p = month.split("/")
    val mm = p.getOrNull(0)?.toIntOrNull() ?: return emptyList()
    val yy = p.getOrNull(1)?.toIntOrNull() ?: return emptyList()
    val count = java.util.Calendar.getInstance().let { c ->
        c.set(java.util.Calendar.YEAR, yy)
        c.set(java.util.Calendar.MONTH, mm - 1)
        c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    }
    val out = ArrayList<String>()
    for (d in count downTo 1) out.add(String.format(java.util.Locale.US, "%04d-%02d-%02d", yy, mm, d))
    return out
}

private fun shortLabel(date: String): String {
    val p = date.split("-")
    if (p.size != 3) return date
    val m = p[1].toIntOrNull() ?: return date
    val d = p[2].toIntOrNull() ?: return date
    return m.toString() + "/" + d
}
