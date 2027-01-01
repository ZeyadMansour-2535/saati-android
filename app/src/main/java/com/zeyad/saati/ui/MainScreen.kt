package com.zeyad.saati.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.Dash
import com.zeyad.saati.DayTarget
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.moneyText
import com.zeyad.saati.MissDay
import com.zeyad.saati.PlanInfo
import com.zeyad.saati.ShiftInfo
import com.zeyad.saati.ampmText
import com.zeyad.saati.orDash
import com.zeyad.saati.shortDate
import com.zeyad.saati.todayISO

@Composable
fun MainScreen(app: AppState) {
    val pal = LocalPal.current
    val p = app.payload
    val d: Dash = p?.data ?: Dash()
    val pl: PlanInfo = p?.plan ?: PlanInfo()
    val s: ShiftInfo = d.shift
    val revToday = app.revenue?.days?.firstOrNull { it.date == todayISO() }

    Column(Modifier.fillMaxSize()) {
        AppBar(title = L("سِجل", "SIJIL"), subtitle = app.greeting(), actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EyeBtn(app)
                GearBtn(app)
                RefreshBtn(app)
            }
        })
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(heroBrush(pal.a2, pal.a1, pal.g1))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeroRing(d.pct, 104, app.show(orDash(d.pay)), L("القبض", "Pay"), "")
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            L("ساعات الشهر", "Month hours"),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            app.show(orDash(d.hours)),
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            L("شهر ", "Month ") + orDash(d.month),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.5.sp
                        )
                    }
                }
                Spacer(Modifier.height(11.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTile(
                        L("إيراد اليوم", "Today"),
                        if (revToday == null || revToday.total <= 0.0) "—" else app.show(moneyText(revToday.total)),
                        Modifier.weight(1f),
                        onHero = true
                    )
                    GlassTile(
                        L("فاضل للهدف", "To target"),
                        app.show(orDash(pl.hoursLeft)) + " " + L("ساعة", "h"),
                        Modifier.weight(1f),
                        onHero = true
                    )
                }
            }

            ShiftCard(app, s)

            val arc = p?.archive
            if (arc != null && arc.month.isNotBlank()) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                L("الشهر اللي فات لسه مفتوح", "Last month is still open"),
                                color = pal.a1,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                arc.month + L(" — تعدّل لحد ", " — editable until ") + shortDate(arc.until),
                                color = pal.ink2,
                                fontSize = 11.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(pal.soft)
                                .border(1.dp, pal.hair, RoundedCornerShape(999.dp))
                                .clickable { app.openArchiveMonth(arc.month) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                L("افتح", "Open"),
                                color = pal.a1,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            if (d.missing.isNotEmpty() || d.vacations.isNotEmpty()) {
                MissCard(app, d.missing, d.vacations)
            }

            GlassCard {
                Text(
                    L("آخر أيام اتسجلت", "Recent days"),
                    color = pal.a1,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                val recent = d.days.takeLast(4).reversed()
                if (recent.isEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(L("لسه مفيش أيام مسجلة الشهر ده.", "No days logged this month yet."), color = pal.ink3, fontSize = 11.5.sp)
                } else {
                    for ((i, dl) in recent.withIndex()) {
                        if (i > 0) Hairline()
                        DayRow(
                            dl.label.ifBlank { shortDate(dl.date) },
                            if (dl.vac) L("اجازة", "Vacation") else ampmText(dl.inT) + " — " + ampmText(dl.out),
                            app.show(dl.hours) + " " + L("ساعة", "h"),
                            accent = true
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(L("سجل الأيام", "Days log"), Modifier.weight(1f)) { app.goScreen("days") }
                GhostButton(L("مكتبة الشهور", "Months"), Modifier.weight(1f)) { app.openMonthsLibrary() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(L("المهام", "Tasks"), Modifier.weight(1f)) { app.goScreen("tasks") }
                PrimaryButton(L("التفاصيل", "Details"), Modifier.weight(1.35f)) { app.goScreen("details") }
            }

            Text(
                L("آخر تحديث ", "Updated ") + orDash(p?.updated) +
                    (if (app.offline) L(" · نسخة محفوظة على الموبايل", " · saved copy on your phone") else ""),
                color = pal.ink3,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun Gauge(pct: Int, pay: String, hours: String) {
    val pal = LocalPal.current
    val target = (pct.coerceIn(0, 100).toFloat() / 100f) * 360f
    val sweep by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 1150, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
    )
    Box(Modifier.size(296.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 20.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = pal.track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke)
            )
            if (sweep > 1f) {
                val brush = Brush.linearGradient(
                    colors = listOf(pal.g1, pal.g2, pal.g3),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, 0f)
                )
                drawArc(
                    brush = brush,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 46.dp)
        ) {
            Text(L("القبض لحد دلوقتي", "Pay so far"), color = pal.ink3, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                pay,
                color = pal.ink,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(hours, color = pal.a1, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(" " + L("ساعة", "hours"), color = pal.ink2, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MissCard(app: AppState, miss: List<MissDay>, vac: List<MissDay>) {
    val pal = LocalPal.current
    CardBox {
        Eyebrow(
            if (miss.isNotEmpty()) L("أيام محتاجة تسجيل", "Days to log") else L("أيام مسجلة اجازة", "Days marked vacation"),
            if (miss.isNotEmpty()) pal.warn else pal.a1
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (m in miss) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(pal.soft)
                        .border(1.dp, pal.warn.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(m.label, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    RowBtn(L("تسجيل الحضور", "Log attendance"), true) {
                        app.openShift(m.date, m.label, true)
                    }
                    Spacer(Modifier.width(8.dp))
                    RowBtn(L("اجازة", "Vacation"), false) {
                        app.dayTarget = DayTarget(m.date, m.label, true)
                        app.openSheet("day")
                    }
                }
            }
            for (v in vac) {
                DayChip(v.label + L(" · اجازة", " · vacation"), pal.a1, pal.a1.copy(alpha = 0.38f), true) {
                    app.dayTarget = DayTarget(v.date, v.label, false)
                    app.openSheet("day")
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        NoteText(
            if (miss.isNotEmpty()) {
                L(
                    "«تسجيل الحضور» بيفتح اليوم ده وتكتب فيه حضور وانصراف. «اجازة» بتحطه اجازة.",
                    "«Log attendance» opens that day so you can write its check-in and check-out. «Vacation» marks it a day off."
                )
            } else {
                L(
                    "دوس على اليوم عشان ترجع الاجازة وتلغى التسجيل.",
                    "Tap a day to bring the vacation back and undo the log."
                )
            }
        )
    }
}

@Composable
private fun RowBtn(label: String, primary: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (primary) Modifier.background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                else Modifier.background(pal.card).border(1.dp, pal.hair, RoundedCornerShape(999.dp))
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            color = if (primary) pal.btnInk else pal.ink2,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun DayChip(label: String, color: Color, border: Color, filled: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (filled) pal.aSoftBg else pal.soft)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ShiftCard(app: AppState, s: ShiftInfo) {
    val pal = LocalPal.current
    val v = app.shiftView()
    val head = if (v.useY) L("شيفت امبارح ", "Yesterday's shift ") + shortDate(v.date)
    else L("شيفت النهارده ", "Today's shift ") + shortDate(v.date)
    val vac = app.isVacation(v.date)
    val revDay = app.revenue?.days?.firstOrNull { it.date == todayISO() }

    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(head, color = pal.a1, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
            if (app.isShiftDouble(v)) {
                Spacer(Modifier.width(6.dp))
                DoubleTag()
            }
            Spacer(Modifier.weight(1f))
            RevBtn { app.openRevenue() }
        }
        if (revDay != null && revDay.total > 0.0) {
            Spacer(Modifier.height(7.dp))
            Text(
                L("إيراد اليوم ", "Today ") + app.show(moneyText(revDay.total)) + " · " +
                    revDay.items.joinToString(" · ") { it.branch + " " + app.show(moneyText(it.amount)) },
                color = pal.ink2,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slot(L("حضور", "Check-in"), ampmText(v.inT), Modifier.weight(1f))
            Slot(L("انصراف", "Check-out"), ampmText(v.out), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton(
                if (vac) L("شيل الاجازة", "Remove vacation") else L("أجازة", "Vacation"),
                Modifier.weight(1f)
            ) { app.toggleTodayVacation() }
            PrimaryButton(
                L("تسجيل الحضور والانصراف", "Log attendance"),
                Modifier.weight(1.6f)
            ) { app.openShift(null, null) }
        }
        val nudge = when {
            v.isOpen -> L("لسه مسجلتش انصراف شيفت ", "No check-out logged for the shift ") + shortDate(v.date)
            s.nudgeIn -> L("لسه مسجلتش حضور النهارده", "You have not logged today's check-in")
            else -> ""
        }
        if (nudge.isNotBlank()) {
            Spacer(Modifier.height(9.dp))
            Text(nudge, color = pal.a1, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Slot(k: String, v: String, modifier: Modifier) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(pal.soft)
            .border(1.dp, pal.hair, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(k, color = pal.ink3, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        Text(
            if (v.isBlank()) "—" else v,
            color = pal.ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun CircleDot(color: Color, size: Int = 6) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(color))
}
