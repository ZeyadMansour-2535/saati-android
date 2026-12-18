package com.zeyad.saati.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.Dash
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.PlanInfo
import com.zeyad.saati.orDash

@Composable
fun DetailsScreen(app: AppState) {
    val pal = LocalPal.current
    val p = app.payload
    val d: Dash = p?.data ?: Dash()
    val pl: PlanInfo = p?.plan ?: PlanInfo()

    Column(Modifier.fillMaxSize()) {
        AppBar(title = L("التفاصيل", "Details"), onBack = { app.screen = "main" }, actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EyeBtn(app)
                GearBtn(app)
                Pill(orDash(d.month))
            }
        })
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CardBox {
                Eyebrow(L("خطة الشهر", "Month plan"), pal.a1)
                Text(
                    L("الوصول لـ ", "Reaching ") + app.show(orDash(pl.target)),
                    color = pal.ink2,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                val lines = orDash(pl.line).split("|")
                for (line in lines) {
                    Text(
                        app.show(line),
                        color = pal.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 26.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                NoteText(app.show(orDash(pl.sub)))
            }

            Section(L("الساعات", "Hours")) {
                RowItem(L("إجمالي ساعات الشهر", "Hours this month"), app.show(orDash(d.hours)))
                RowItem(L("سعر الساعة", "Hour rate"), app.show(orDash(d.rate)), last = d.offDays == null)
                if (d.offDays != null) {
                    RowItem(
                        L("أيام عدت من غير شغل", "Days passed with no work"),
                        offText(d.offDays, d.offMarked),
                        accent = true,
                        last = true
                    )
                }
            }

            Section(L("القبض", "Pay")) {
                RowItem(L("القبض لحد دلوقتي", "Pay so far"), app.show(orDash(d.pay)), accent = true)
                RowItem(L("القبض + النت", "Pay + net"), app.show(orDash(d.payNet)), accent = true, last = true)
            }

            Section(L("الأهداف", "Targets")) {
                RowItem(L("فاضل للـ300 ساعة", "Left to 300 hours"), app.show(orDash(d.left300)))
                RowItem(L("فاضل للـ208 ساعة", "Left to 208 hours"), app.show(orDash(d.left208)))
                RowItem(L("القبض لو وصلت 300", "Pay at 300 hours"), app.show(orDash(d.pay300)), accent = true)
                RowItem(L("القبض لو وصلت 208", "Pay at 208 hours"), app.show(orDash(d.pay208)), accent = true, last = true)
            }

            Hair()
            GhostButton(L("رابط البيانات", "Data link"), Modifier.fillMaxWidth()) { app.screen = "setup" }

            Text(
                L("الإصدار ", "Version ") + com.zeyad.saati.BuildConfig.VERSION_NAME +
                    L(" · ", " · ") + orDash(d.month) + L(" · آخر تحديث ", " · Updated ") + orDash(p?.updated),
                color = pal.ink3,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)
            )
        }
    }
}

private fun offText(days: Int?, marked: Int?): String {
    val dd = days ?: 0
    val mk = marked ?: 0
    return if (com.zeyad.saati.Lang.en) {
        dd.toString() + (if (dd == 1) " day" else " days") + (if (mk > 0) " (" + mk + " vacation)" else "")
    } else {
        dd.toString() + " يوم" + (if (mk > 0) " (منها " + mk + " أجازة)" else "")
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    val pal = LocalPal.current
    Column {
        Text(
            title,
            color = pal.ink3,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        CardBox(padding = 0.dp) { content() }
    }
}

@Composable
private fun RowItem(label: String, value: String, accent: Boolean = false, last: Boolean = false) {
    val pal = LocalPal.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = pal.ink2, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(
                value,
                color = if (accent) pal.a1 else pal.ink,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (!last) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(pal.hair))
        }
    }
}
