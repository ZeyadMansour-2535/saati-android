package com.zeyad.saati.ui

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.moneyText
import com.zeyad.saati.parseNum

val BRANCHES = listOf("القديمة", "الجديدة", "دكتورة ميادة")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevenueSheet(app: AppState) {
    val pal = LocalPal.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val edits = app.revEdits
    var total = 0.0
    for (e in edits) total += parseNum(e.amount) ?: 0.0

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
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                L("إيرادات ", "Revenue for ") + app.revenueLabel,
                color = pal.ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                L(
                    "اكتب كل فرع شغلت فيه وقيمته. الحضور والانصراف مالهمش علاقة.",
                    "Write every branch you worked in and what it made. Attendance is separate."
                ),
                color = pal.ink3,
                fontSize = 11.5.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                edits.forEachIndexed { i, e ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(pal.soft)
                            .border(1.dp, pal.hair, RoundedCornerShape(14.dp))
                            .padding(11.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (i == 0) L("الشيفت الأول", "First entry") else L("الشيفت التاني", "Entry ") + (i + 1),
                                color = pal.ink3,
                                fontSize = 10.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (edits.size > 1) {
                                Text(
                                    L("مسح", "Remove"),
                                    color = pal.bad,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { app.removeRevRow(i) }
                                )
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (b in BRANCHES) {
                                val on = e.branch == b
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .then(
                                            if (on) Modifier.background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                                            else Modifier.background(pal.card).border(1.dp, pal.line2, RoundedCornerShape(999.dp))
                                        )
                                        .clickable { app.updateRev(i, branch = b) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        b,
                                        color = if (on) pal.btnInk else pal.ink2,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = e.amount,
                            onValueChange = { v ->
                                val clean = v.filter { it.isDigit() || it == '.' || it == '٠' || it == '١' || it == '٢' || it == '٣' || it == '٤' || it == '٥' || it == '٦' || it == '٧' || it == '٨' || it == '٩' }
                                app.updateRev(i, amount = clean)
                            },
                            singleLine = true,
                            placeholder = { Text(L("المبلغ", "Amount"), color = pal.ph, fontSize = 15.sp) },
                            textStyle = TextStyle(color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = pal.a1,
                                unfocusedBorderColor = pal.hair,
                                cursorColor = pal.a1,
                                focusedContainerColor = pal.card,
                                unfocusedContainerColor = pal.card
                            ),
                            trailingIcon = {
                                Text(L("ج.م", "EGP"), color = pal.ink3, fontSize = 11.sp)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (edits.size < 6) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, pal.line2, RoundedCornerShape(12.dp))
                            .clickable { app.addRevRow() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            L("+ فرع تاني", "+ Another branch"),
                            color = pal.ink2,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            val saved = app.revenue?.days?.firstOrNull { it.date == app.revenueDate }?.items.orEmpty()
            if (saved.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                if (!app.revDayConfirm) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, pal.bad.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { app.revDayConfirm = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            L("مسح إيراد اليوم كله", "Delete the whole day's revenue"),
                            color = pal.bad,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(pal.bad.copy(alpha = 0.10f))
                            .border(1.dp, pal.bad.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            L(
                                "هيمسح كل تسجيل اليوم ده خلاص (" + saved.size + " تسجيل). مش هينفع يترجع.",
                                "This deletes every entry for this day (" + saved.size + "). It cannot be undone."
                            ),
                            color = pal.ink,
                            fontSize = 11.5.sp,
                            lineHeight = 17.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, pal.line2, RoundedCornerShape(10.dp))
                                    .clickable { app.revDayConfirm = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(L("لأ خلاص", "Keep it"), color = pal.ink2, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(pal.bad)
                                    .clickable {
                                        if (!app.revBusy) app.deleteRevenueDay()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (app.revBusy) L("بيمسح...", "Deleting...") else L("أيوه امسح", "Yes, delete"),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            if (app.revNote.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(app.revNote, color = pal.bad, fontSize = 12.sp)
            }

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(L("إجمالي اليوم", "Day total"), color = pal.ink2, fontSize = 12.5.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    app.show(moneyText(total)),
                    color = pal.ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(L("إلغاء", "Cancel"), Modifier.weight(1f)) { app.closeSheet() }
                PrimaryButton(
                    if (app.revBusy) L("بيسجل...", "Saving...") else L("حفظ", "Save"),
                    Modifier.weight(1.35f)
                ) { app.saveRevenue() }
            }
            Spacer(Modifier.width(4.dp))
        }
    }
}
