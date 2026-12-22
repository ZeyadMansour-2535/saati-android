package com.zeyad.saati.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import com.zeyad.saati.ampmText
import com.zeyad.saati.cnt
import com.zeyad.saati.orDash

@Composable
fun ArchiveScreen(app: AppState) {
    val pal = LocalPal.current
    val month = app.archiveMonth
    val p = app.archivePayload()
    val d = p?.data
    val days: List<DayLog> = d?.days ?: emptyList()

    Column(Modifier.fillMaxSize()) {
        AppBar(
            title = if (month.isBlank()) L("الأرشيف", "Archive") else month,
            onBack = { app.screen = "main" },
            actions = {
                Pill(if (days.isEmpty()) L("فاضي", "Empty") else cnt(days.size, "يوم", "day", "days"))
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (d == null) {
                NoteText(L("مفيش لقطة محفوظة للشهر ده.", "No saved copy for this month."))
            } else {
                CardBox {
                    Text(
                        L("إجمالي الشهر", "Month total"),
                        color = pal.ink3,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            app.show(orDash(d.hours)),
                            color = pal.ink,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            L("ساعة", "hours"),
                            color = pal.ink2,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        L("القبض ", "Pay ") + app.show(orDash(d.pay)),
                        color = pal.a1,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                for (day in days) {
                    ArchiveDayRow(app, day)
                }

                Spacer(Modifier.height(6.dp))
                GhostButton(L("تحميل ملف الشهر (PDF)", "Download month file (PDF)"), Modifier.fillMaxWidth()) {
                    app.downloadPdf(month)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ArchiveDayRow(app: AppState, d: DayLog) {
    val pal = LocalPal.current
    val right = if (d.vac) {
        L("اجازة", "Vacation")
    } else {
        (if (d.inT.isBlank()) "—" else ampmText(d.inT)) + "  ←  " + (if (d.out.isBlank()) "—" else ampmText(d.out))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(d.label, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        if (d.double) {
            Spacer(Modifier.width(6.dp))
            DoubleTag()
        }
        Spacer(Modifier.width(10.dp))
        Text(
            right,
            color = if (d.vac) pal.a1 else pal.ink2,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (d.hours.isBlank()) "" else app.show(d.hours) + L(" س", "h"),
            color = pal.a1,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
