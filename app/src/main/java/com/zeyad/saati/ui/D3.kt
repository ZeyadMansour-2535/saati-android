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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal

/** تدرّج الهوية — من لون التطبيق لغامق أكتر */
fun heroBrush(a1: Color, a2: Color, deep: Color): Brush =
    Brush.linearGradient(listOf(a2, a1, deep))

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(20.dp))
            .padding(13.dp)
    ) { content() }
}

@Composable
fun GlassTile(label: String, value: String, modifier: Modifier = Modifier, onHero: Boolean = false) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (onHero) Color.White.copy(alpha = 0.14f) else pal.soft)
            .border(1.dp, if (onHero) Color.White.copy(alpha = 0.18f) else pal.hair, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(label, color = if (onHero) Color.White.copy(alpha = 0.78f) else pal.ink3, fontSize = 10.sp)
        Text(
            value,
            color = if (onHero) Color.White else pal.ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/** العداد الدائري جوه الهيرو */
@Composable
fun HeroRing(pct: Int, size: Int, big: String, small: String, unit: String) {
    val sweep = (pct.coerceIn(0, 100) / 100f) * 360f
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size.dp)) {
        Canvas(Modifier.size(size.dp)) {
            val stroke = size.dp.toPx() * 0.075f
            drawCircle(Color.White.copy(alpha = 0.22f), radius = (size.dp.toPx() - stroke) / 2f, style = Stroke(stroke))
            if (sweep > 0f) {
                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(small, color = Color.White.copy(alpha = 0.75f), fontSize = 9.sp)
            Text(big, color = Color.White, fontSize = (size / 5).sp, fontWeight = FontWeight.ExtraBold)
            if (unit.isNotBlank()) Text(unit, color = Color.White.copy(alpha = 0.75f), fontSize = 9.sp)
        }
    }
}

/** عملة صغيرة لأيقونة الإيرادات */
@Composable
fun CoinIcon(color: Color, size: Int = 15) {
    Canvas(Modifier.size(size.dp)) {
        val r = this.size.minDimension * 0.40f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color, radius = r, center = c, style = Stroke(1.6f))
        drawLine(color, Offset(c.x, c.y - r * 0.55f), Offset(c.x, c.y + r * 0.55f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    }
}

/** شريط التنقّل السفلي */
@Composable
fun BottomNav(app: AppState) {
    val pal = LocalPal.current
    val tabs = listOf(
        Triple("main", L("الرئيسية", "Home"), "home"),
        Triple("month", L("الشهر", "Month"), "month"),
        Triple("revenue", L("الإيرادات", "Revenue"), "revenue"),
        Triple("profile", L("حسابي", "Account"), "me")
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(999.dp))
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for ((route, label, icon) in tabs) {
            val on = app.screen == route
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { app.tabTo(route) }
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                when (icon) {
                    "home" -> Icon(Icons.Filled.Home, null, tint = if (on) pal.a1 else pal.ink3, modifier = Modifier.size(18.dp))
                    "month" -> Icon(Icons.Filled.DateRange, null, tint = if (on) pal.a1 else pal.ink3, modifier = Modifier.size(18.dp))
                    "revenue" -> CoinIcon(if (on) pal.a1 else pal.ink3, 18)
                    else -> Icon(Icons.Filled.Person, null, tint = if (on) pal.a1 else pal.ink3, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    label,
                    color = if (on) pal.a1 else pal.ink3,
                    fontSize = 9.sp,
                    fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Bold
                )
            }
        }
    }
}

/** صف يوم في القوايم */
@Composable
fun DayRow(day: String, mid: String, amount: String, accent: Boolean = false, onClick: (() -> Unit)? = null) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(day, color = pal.ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(46.dp))
        Text(mid, color = pal.ink3, fontSize = 10.5.sp, modifier = Modifier.weight(1f))
        Text(amount, color = if (accent) pal.a1 else pal.ink2, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** شبكة أيام الشهر — كثافة اللون على قد الشغل */
@Composable
fun HeatGrid(month: String, days: List<com.zeyad.saati.DayLog>, onDay: (com.zeyad.saati.DayLog?) -> Unit) {
    val pal = LocalPal.current
    val parts = month.split("/")
    val mm = parts.getOrNull(0)?.toIntOrNull() ?: return
    val yy = parts.getOrNull(1)?.toIntOrNull() ?: return
    val cal = java.util.Calendar.getInstance()
    cal.set(java.util.Calendar.YEAR, yy)
    cal.set(java.util.Calendar.MONTH, mm - 1)
    cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
    val offset = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1
    val count = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    val byDay = HashMap<Int, com.zeyad.saati.DayLog>()
    for (d in days) {
        val p2 = d.date.split("-")
        val n = p2.getOrNull(2)?.toIntOrNull()
        if (n != null) byDay[n] = d
    }
    val today = java.util.Calendar.getInstance()
    val isThisMonth = today.get(java.util.Calendar.MONTH) + 1 == mm && today.get(java.util.Calendar.YEAR) == yy
    val todayDay = today.get(java.util.Calendar.DAY_OF_MONTH)

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        var d = 1 - offset
        while (d <= count) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until 7) {
                    val n = d + i
                    if (n < 1 || n > count) {
                        Box(Modifier.weight(1f).height(30.dp))
                    } else {
                        val log = byDay[n]
                        val hrs = log?.hours?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
                        val vac = log?.vac == true
                        val isToday = isThisMonth && n == todayDay
                        val bg = when {
                            isToday -> pal.a1
                            vac -> pal.soft
                            hrs <= 0.0 -> pal.soft
                            hrs <= 7.0 -> pal.aSoftBg
                            hrs <= 9.5 -> pal.a1.copy(alpha = 0.45f)
                            else -> pal.a1.copy(alpha = 0.72f)
                        }
                        val fg = when {
                            isToday -> pal.btnInk
                            hrs > 9.5 -> Color.White
                            hrs > 0.0 -> pal.ink
                            else -> pal.ink3
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(bg)
                                .border(
                                    1.dp,
                                    if (vac) pal.warn.copy(alpha = 0.5f) else pal.hair,
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable { onDay(log) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (vac) "✕" else n.toString(),
                                color = fg,
                                fontSize = 10.sp,
                                fontWeight = if (hrs > 0.0 || isToday) FontWeight.ExtraBold else FontWeight.Normal
                            )
                        }
                    }
                }
                d += 7
            }
        }
    }
}

@Composable
fun Hairline() {
    val pal = LocalPal.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(pal.hair))
}
