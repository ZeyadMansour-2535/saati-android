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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.MonthEntry
import com.zeyad.saati.orDash

/** زرار صغير في بار سجل الأيام: مكتبة الشهور */
@Composable
fun LibBtn(onClick: () -> Unit) {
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
        Canvas(Modifier.width(12.dp).height(12.dp)) {
            val s = size.minDimension
            val g = s * 0.12f
            val cell = (s - g) / 2f
            val r = cell * 0.28f
            drawRoundRect(
                color = pal.ink2,
                topLeft = Offset(0f, 0f),
                size = Size(cell, cell),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
            )
            drawRoundRect(
                color = pal.ink2,
                topLeft = Offset(cell + g, 0f),
                size = Size(cell, cell),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
            )
            drawRoundRect(
                color = pal.ink2,
                topLeft = Offset(0f, cell + g),
                size = Size(cell, cell),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
            )
            drawRoundRect(
                color = pal.ink2,
                topLeft = Offset(cell + g, cell + g),
                size = Size(cell, cell),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
            )
        }
        Text(
            L("مكتبة الشهور", "Months"),
            color = pal.ink2,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthsSheet(app: AppState) {
    val pal = LocalPal.current
    val current = app.payload?.data?.month.orEmpty()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { app.closeSheet() },
        sheetState = sheetState,
        containerColor = pal.card,
        contentColor = pal.ink,
        dragHandle = { SheetGrab() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(L("مكتبة الشهور", "Months"), color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                L(
                    "دوس على أي شهر تفتح أيامه وتعدّل فيها.",
                    "Tap any month to open its days and edit them."
                ),
                color = pal.ink3,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(4.dp))
            if (app.months.isEmpty()) {
                Text(
                    if (app.monthsBusy) L("بجيب الشهور...", "Loading months...")
                    else L("مش قادر أجيب الشهور. جرّب تاني.", "Could not load the months. Try again."),
                    color = pal.ink2,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                for (m in app.months) MonthRow(app, m, m.month == current)
            }
        }
    }
}

@Composable
private fun MonthRow(app: AppState, m: MonthEntry, isCurrent: Boolean) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isCurrent) pal.aSoftBg else pal.soft)
            .border(
                1.dp,
                if (isCurrent) pal.a1.copy(alpha = 0.5f) else pal.hair,
                RoundedCornerShape(14.dp)
            )
            .clickable { app.openMonth(m.month) }
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(m.month, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        if (isCurrent) {
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    L("الحالي", "Current"),
                    color = pal.btnInk,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (m.hours.isNotBlank()) {
            Text(
                app.show(m.hours) + L(" س", "h"),
                color = pal.ink3,
                fontSize = 12.sp
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            if (m.pay.isBlank()) "—" else app.show(m.pay),
            color = if (m.pay.isBlank()) pal.ink3 else pal.a1,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.width(6.dp))
        Text("‹", color = pal.ph, fontSize = 15.sp)
    }
}
