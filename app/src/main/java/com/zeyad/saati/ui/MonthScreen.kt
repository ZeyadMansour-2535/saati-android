package com.zeyad.saati.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.DayLog
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.MissDay
import com.zeyad.saati.ampmText
import com.zeyad.saati.cnt
import com.zeyad.saati.orDash

/** شهر من المكتبة: أيامه، تعديل أي يوم، وأزرار الملف */
@Composable
fun MonthScreen(app: AppState) {
    val pal = LocalPal.current
    val mv = app.monthView
    val month = app.viewMonth
    val days = mv?.days ?: emptyList()
    val miss = mv?.missing ?: emptyList()

    Column(Modifier.fillMaxSize()) {
        AppBar(
            title = month,
            onBack = { app.goScreen("days") },
            actions = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pill(L("سجل الأيام", "Days log")) { app.goScreen("days") }
                    LibBtn { app.openMonthsLibrary() }
                    Pill(if (days.isEmpty()) L("فاضي", "Empty") else cnt(days.size, "يوم", "day", "days"))
                }
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (mv == null) {
                if (app.monthBusy) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 30.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = pal.a1, modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                    }
                } else {
                    NoteText(L("مش قادر أجيب الشهر ده.", "Could not load this month."))
                    GhostButton(L("جرّب تاني", "Try again"), Modifier.fillMaxWidth()) { app.refreshMonth() }
                }
            } else {
                CardBox {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            app.show(orDash(mv.hours)),
                            color = pal.ink,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            L("ساعة", "hours"),
                            color = pal.ink2,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            L("القبض ", "Pay ") + app.show(orDash(mv.pay)),
                            color = pal.a1,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    NoteText(
                        L(
                            "دوس على أي يوم عشان تعدّل وقته. التعديل بيتكتب في ورقة الشهر ده، والقبض بيتحسب من الشيت زي ما هو.",
                            "Tap a day to edit its times. Changes are written to this month's tab, and pay is recalculated by the sheet as always."
                        )
                    )
                }

                GlassCard {
                    Text(
                        L("خريطة الشهر", "Month map"),
                        color = pal.a1,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(8.dp))
                    HeatGrid(month, days) { log ->
                        if (log != null) app.openShift(log.date, log.label)
                    }
                }

                if (miss.isNotEmpty()) {
                    CardBox(borderColor = pal.warn.copy(alpha = 0.35f)) {
                        Eyebrow(L("أيام محتاجة تسجيل", "Days to log"), pal.warn)
                        for (m in miss) MissRow(app, m)
                    }
                }

                if (days.isEmpty()) {
                    EmptyBox(L("مفيش أيام مسجلة في الشهر ده.", "No days logged in this month."))
                }
                for (d in days) MonthDayRow(app, d)

                Spacer(Modifier.height(6.dp))
                PdfButtons(app, month)
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun MonthDayRow(app: AppState, d: DayLog) {
    val pal = LocalPal.current
    val right = if (d.vac) {
        L("اجازة", "Vacation")
    } else {
        (if (d.inT.isBlank()) "—" else ampmText(d.inT)) + "  ←  " + (if (d.out.isBlank()) "—" else ampmText(d.out))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(18.dp))
            .clickable { app.openShift(d.date, d.label) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(d.label, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        if (d.double) {
            Spacer(Modifier.width(6.dp))
            DoubleTag()
        }
        Spacer(Modifier.width(12.dp))
        Text(
            right,
            color = if (d.vac) pal.a1 else pal.ink2,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (d.hours.isBlank()) "" else app.show(d.hours) + L(" س", "h"),
            color = pal.a1,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.width(8.dp))
        Text("✎", color = pal.ink3, fontSize = 14.sp)
    }
}

@Composable
private fun MissRow(app: AppState, m: MissDay) {
    val pal = LocalPal.current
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
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(pal.aSoftBg)
                .clickable { app.openShift(m.date, m.label, true) }
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                L("تسجيل الحضور", "Log attendance"),
                color = pal.a1,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
