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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.DayLog
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.ampmText
import com.zeyad.saati.cnt
import com.zeyad.saati.shortDate

@Composable
fun DaysScreen(app: AppState) {
    val pal = LocalPal.current
    val p = app.payload
    val v = app.shiftView()
    val serverDays = p?.data?.days ?: emptyList()
    // اليوم المفتوح بيظهر في السجل على طول، مش لما يخلص
    val days = if (v.date.isNotBlank() && (v.inT.isNotBlank() || v.out.isNotBlank()) &&
        serverDays.none { it.date == v.date }
    ) {
        serverDays + DayLog(v.date, dayLabel(v.date), v.inT, v.out, "", false)
    } else {
        serverDays
    }
    val arc = p?.archive

    Column(Modifier.fillMaxSize()) {
        AppBar(title = L("سجل الأيام", "Days log"), onBack = { app.screen = "main" }, actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LibBtn { app.openMonthsLibrary() }
                Pill(if (days.isEmpty()) L("فاضي", "Empty") else cnt(days.size, "يوم", "day", "days"))
            }
        })
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (arc != null) {
                CardBox(borderColor = pal.a1.copy(alpha = 0.35f)) {
                    Eyebrow(L("سجل ", "Log for ") + arc.month + L(" جاهز كـ PDF", " is ready as a PDF"), pal.a1)
                    NoteText(
                        L("متاح لحد ", "Available until ") + shortDate(arc.until) +
                            L("، وبعد كده بيتشال من الصفحة.", ", then it is removed from this page.")
                    )
                    Spacer(Modifier.height(10.dp))
                    PdfButtons(app, arc.month)
                }
            }
            CardBox {
                Eyebrow(L("ملف الشهر", "Month file"), pal.a1)
                NoteText(
                    L(
                        "تقدر تنزّل ملف PDF بأيام الشهر اللي اتسجلت لحد دلوقتي، في أي وقت. ولو نزّلته بيفتح لوحده بعد التنزيل.",
                        "Download a PDF of the days logged so far this month, any time. It opens by itself once it has downloaded."
                    )
                )
                Spacer(Modifier.height(10.dp))
                PdfButtons(app, p?.data?.month ?: "")
            }
            if (days.isEmpty()) {
                EmptyBox(L("مفيش أيام مسجلة الشهر ده لسه.", "No days logged this month yet."))
            }
            for (d in days) DayRow(app, d)

            Spacer(Modifier.height(4.dp))
            Text(
                L(
                    "نزّل PDF بينزّل الملف في التنزيلات ويفتحه لوحده على طول.",
                    "Download PDF saves the file to Downloads and opens it by itself."
                ),
                color = pal.ink3,
                fontSize = 11.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                L(
                    "شارك PDF بيفتح قائمة مشاركة أندرويد (واتساب، تليجرام، إيميل...).",
                    "Share PDF opens the Android share sheet (WhatsApp, Telegram, email...)."
                ),
                color = pal.ink3,
                fontSize = 11.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DayRow(app: AppState, d: DayLog) {
    val pal = LocalPal.current
    val right = if (d.vac) {
        L("اجازة", "Vacation")
    } else {
        (if (d.inT.isBlank()) "—" else ampmText(d.inT)) + "  ←  " + (if (d.out.isBlank()) "—" else ampmText(d.out))
    }
    val base = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(pal.card)
        .border(1.dp, pal.hair, RoundedCornerShape(18.dp))
    val rowMod = if (d.vac) base else base.clickable { app.openShift(d.date, d.label) }

    Row(
        modifier = rowMod.padding(horizontal = 16.dp, vertical = 14.dp),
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
            fontWeight = if (d.vac) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (d.hours.isBlank()) "" else app.show(d.hours) + L(" س", "h"),
            color = pal.a1,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
        if (!d.vac) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.Edit, contentDescription = null, tint = pal.ink3, modifier = Modifier.width(16.dp))
        }
    }
}

/** "2026-12-18" -> "12/18" */
private fun dayLabel(date: String): String {
    val m = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").find(date.trim()) ?: return date
    val mo = m.groupValues[2].toIntOrNull() ?: return date
    val d = m.groupValues[3].toIntOrNull() ?: return date
    return mo.toString() + "/" + d.toString()
}

@Composable
fun SectionLabel(text: String) {
    val pal = LocalPal.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(pal.hair))
    Text(text, color = pal.ink3, fontSize = 12.sp)
}
