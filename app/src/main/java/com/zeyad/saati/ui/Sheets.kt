package com.zeyad.saati.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.Accent
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.PRESETS
import com.zeyad.saati.cnt
import com.zeyad.saati.inferP
import com.zeyad.saati.pad2
import com.zeyad.saati.parseT
import com.zeyad.saati.sameAs
import com.zeyad.saati.shiftLabel
import com.zeyad.saati.shortDate
import com.zeyad.saati.swatchColor
import com.zeyad.saati.todayISO
import java.util.Calendar
import java.util.TimeZone

@Composable
fun SheetGrab() {
    val pal = LocalPal.current
    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.width(38.dp).height(4.dp).clip(RoundedCornerShape(999.dp)).background(pal.line2))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskSheet(app: AppState) {
    val pal = LocalPal.current
    var text by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(todayISO()) }
    var time by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { app.sheet = "" },
        sheetState = sheetState,
        containerColor = pal.card,
        contentColor = pal.ink,
        dragHandle = { SheetGrab() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(L("مهمة جديدة", "New task"), color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            NoteText(
                L(
                    "بتتكتب في ورقة «مهامي» في نفس الشيت، وتظهر هنا على طول.",
                    "Written to the «مهامي» sheet and shows here right away."
                )
            )
            FieldLabel(L("المهمة", "Task"))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(L("اكتب المهمة...", "Write the task..."), color = pal.ph, fontSize = 15.sp) },
                textStyle = TextStyle(color = pal.ink, fontSize = 16.sp),
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = pal.a1,
                    unfocusedBorderColor = pal.hair,
                    cursorColor = pal.a1,
                    focusedContainerColor = pal.soft,
                    unfocusedContainerColor = pal.soft
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FieldBox(L("التاريخ", "Date"), date, Modifier.weight(1f)) { pickDate = true }
                FieldBox(L("الوقت (اختياري)", "Time (optional)"), time, Modifier.weight(1f)) { pickTime = true }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(L("إلغاء", "Cancel"), Modifier.weight(1f)) { app.sheet = "" }
                PrimaryButton(L("إضافة", "Add"), Modifier.weight(1.35f)) {
                    val t = text.trim()
                    if (t.isBlank()) {
                        note = L("اكتب المهمة الأول.", "Write the task first.")
                    } else {
                        app.addTask(t.take(200), if (date.isBlank()) todayISO() else date, time)
                    }
                }
            }
            if (note.isNotBlank()) {
                Text(note, color = pal.bad, fontSize = 12.5.sp)
            }
        }
    }

    if (pickDate) {
        val dp = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    val ms = dp.selectedDateMillis
                    if (ms != null) date = isoFromMillis(ms)
                    pickDate = false
                }) { Text(L("تم", "OK")) }
            },
            dismissButton = {
                TextButton(onClick = { pickDate = false }) { Text(L("إلغاء", "Cancel")) }
            }
        ) {
            DatePicker(state = dp)
        }
    }

    if (pickTime) {
        TimeDialog(
            initial = time,
            onDone = {
                time = it
                pickTime = false
            },
            onCancel = { pickTime = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initial: String, onDone: (String) -> Unit, onCancel: () -> Unit) {
    val m = Regex("^(\\d{1,2}):(\\d{2})$").find(initial.trim())
    val hh = m?.groupValues?.get(1)?.toIntOrNull() ?: 9
    val mm = m?.groupValues?.get(2)?.toIntOrNull() ?: 0
    val state = rememberTimePickerState(initialHour = hh, initialMinute = mm, is24Hour = true)
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = {
            TextButton(onClick = { onDone(pad2(state.hour) + ":" + pad2(state.minute)) }) {
                Text(L("تم", "OK"))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(L("إلغاء", "Cancel")) }
        },
        title = { Text(L("الوقت", "Time")) },
        text = { TimePicker(state = state) }
    )
}

private fun isoFromMillis(ms: Long): String {
    val c = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    c.timeInMillis = ms
    return c.get(Calendar.YEAR).toString() + "-" + pad2(c.get(Calendar.MONTH) + 1) + "-" + pad2(c.get(Calendar.DAY_OF_MONTH))
}

@Composable
private fun FieldBox(k: String, v: String, modifier: Modifier, onClick: () -> Unit) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(pal.soft)
            .border(1.dp, pal.hair, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(k, color = pal.ink3, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            if (v.isBlank()) "—" else v,
            color = pal.ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    count: Int,
    label: (Int) -> String,
    index: Int,
    onIndexChange: (Int) -> Unit,
    itemHeight: Dp = 44.dp,
    visible: Int = 5,
    width: Dp = 74.dp
) {
    val pal = LocalPal.current
    val density = LocalDensity.current
    val itemPx = with(density) { itemHeight.toPx() }
    val state = rememberLazyListState(initialFirstVisibleItemIndex = index.coerceIn(0, count - 1))
    val fling = rememberSnapFlingBehavior(lazyListState = state)

    LaunchedEffect(index) {
        if (!state.isScrollInProgress) {
            val cur = state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > itemPx / 2f) 1 else 0
            if (cur != index) state.scrollToItem(index)
        }
    }
    LaunchedEffect(state.isScrollInProgress) {
        if (!state.isScrollInProgress) {
            val i = (state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > itemPx / 2f) 1 else 0)
                .coerceIn(0, count - 1)
            onIndexChange(i)
        }
    }

    LazyColumn(
        state = state,
        flingBehavior = fling,
        modifier = Modifier.height(itemHeight * visible).width(width),
        contentPadding = PaddingValues(vertical = itemHeight * ((visible - 1) / 2)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(count) { i ->
            Box(Modifier.height(itemHeight).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    label(i),
                    color = if (i == index) pal.ink else pal.ink3,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftSheet(app: AppState) {
    val pal = LocalPal.current
    val t = app.shiftTarget
    var inOn by remember { mutableStateOf(t.inOn) }
    var outOn by remember { mutableStateOf(t.outOn) }
    var inH by remember { mutableStateOf(t.inH) }
    var inM by remember { mutableStateOf(t.inM) }
    var inP by remember { mutableStateOf(t.inP) }
    var outH by remember { mutableStateOf(t.outH) }
    var outM by remember { mutableStateOf(t.outM) }
    var outP by remember { mutableStateOf(t.outP) }
    var note by remember { mutableStateOf("") }
    var armed by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { app.sheet = "" },
        sheetState = sheetState,
        containerColor = pal.card,
        contentColor = pal.ink,
        dragHandle = { SheetGrab() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        L("الحضور والانصراف", "Attendance"),
                        color = pal.ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(shiftLabel(t), color = pal.ink3, fontSize = 12.sp)
                }
                if (t.edit && !t.miss) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, if (armed) pal.bad else pal.hair, RoundedCornerShape(999.dp))
                            .clickable {
                                if (!armed) armed = true else app.clearDay()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (armed) L("متأكد؟", "Sure?") else L("امسح اليوم", "Delete day"),
                            color = if (armed) pal.bad else pal.ink3,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                Chip(L("ضبل ١٠ص ← ١ص", "Double 10 AM → 1 AM")) {
                    inH = 10; inM = 0; inP = "ص"; inOn = true
                    outH = 1; outM = 0; outP = "ص"; outOn = true
                    note = L("الضبل: ١٠ الصبح لـ ١ الصبح = ١٥ ساعة.", "Double: 10 AM to 1 AM = 15 hours.")
                }
                Chip(L("الوقت الحالي", "Now")) {
                    val c = Calendar.getInstance()
                    val h24 = c.get(Calendar.HOUR_OF_DAY)
                    inH = ((h24 + 11) % 12) + 1
                    inM = c.get(Calendar.MINUTE)
                    inP = if (h24 < 12) "ص" else "م"
                    inOn = true
                    outOn = false
                    note = ""
                }
            }

            FieldHead(L("حضور", "Check-in"), inOn) { inOn = !inOn }
            WheelRow(inOn, inH, inM, inP, { inH = it }, { inM = it }, { inP = it }, 3)
            WarnLine(if (inOn && t.origIn.isNotBlank() && !sameAs("in", t.origIn, inH, inM, inP)) {
                L("هيتبدّل من ", "Replacing ") + t.origIn + L(" لـ ", " with ") + inH + ":" + pad2(inM) + inP
            } else "")

            FieldHead(L("انصراف", "Check-out"), outOn) { outOn = !outOn }
            WheelRow(outOn, outH, outM, outP, { outH = it }, { outM = it }, { outP = it }, 3)
            WarnLine(if (outOn && t.origOut.isNotBlank() && !sameAs("out", t.origOut, outH, outM, outP)) {
                L("هيتبدّل من ", "Replacing ") + t.origOut + L(" لـ ", " with ") + outH + ":" + pad2(outM) + outP
            } else "")

            if (note.isNotBlank()) {
                Text(note, color = pal.warn, fontSize = 12.sp)
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(L("إلغاء", "Cancel"), Modifier.weight(1f)) { app.sheet = "" }
                PrimaryButton(L("حفظ", "Save"), Modifier.weight(1.35f)) {
                    app.saveShift(inOn, outOn, inH, inM, inP, outH, outM, outP)
                }
            }
        }
    }
}

@Composable
private fun FieldHead(label: String, on: Boolean, onToggle: () -> Unit) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = pal.ink2, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .then(
                    if (on) Modifier.background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                    else Modifier.border(1.dp, pal.hair, RoundedCornerShape(999.dp))
                )
                .clickable { onToggle() }
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                if (on) L("مفعّل", "On") else L("متوقف", "Off"),
                color = if (on) pal.btnInk else pal.ink3,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WarnLine(text: String) {
    val pal = LocalPal.current
    if (text.isNotBlank()) {
        Text(text, color = pal.warn, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
    }
}

@Composable
private fun Chip(label: String, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(pal.soft)
            .border(1.dp, pal.hair, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, color = pal.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WheelRow(
    enabled: Boolean,
    h: Int,
    m: Int,
    p: String,
    onH: (Int) -> Unit,
    onM: (Int) -> Unit,
    onP: (String) -> Unit,
    visible: Int = 3
) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.38f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(vertical = 44.dp * ((visible - 1) / 2))
                    .clip(RoundedCornerShape(12.dp))
                    .background(pal.a1.copy(alpha = 0.07f))
                    .border(1.dp, pal.hair, RoundedCornerShape(12.dp))
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                WheelPicker(
                    count = 12,
                    label = { (it + 1).toString() },
                    index = (h - 1).coerceIn(0, 11),
                    onIndexChange = { onH(it + 1) },
                    visible = visible
                )
                Text(":", color = pal.ink3, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                WheelPicker(
                    count = 60,
                    label = { pad2(it) },
                    index = m.coerceIn(0, 59),
                    onIndexChange = onM,
                    visible = visible
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AmpBtn("ص", p == "ص") { onP("ص") }
            AmpBtn("م", p == "م") { onP("م") }
        }
    }
}

@Composable
private fun AmpBtn(label: String, on: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = Modifier
            .size(width = 46.dp, height = 38.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (on) Modifier.background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                else Modifier.background(pal.soft).border(1.dp, pal.hair, RoundedCornerShape(12.dp))
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (on) pal.btnInk else pal.ink3, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (selected) Modifier.background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                else Modifier.background(pal.soft).border(1.dp, pal.hair, RoundedCornerShape(999.dp))
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            label,
            color = if (selected) pal.btnInk else pal.ink2,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsLabel(text: String) {
    val pal = LocalPal.current
    Text(
        text,
        color = pal.ink3,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(app: AppState) {
    val pal = LocalPal.current
    var hue by remember { mutableStateOf(app.accent.h) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { app.sheet = "" },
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
                .padding(bottom = 24.dp)
        ) {
            Text(L("الإعدادات", "Settings"), color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)

            SettingsLabel(L("المظهر", "Theme"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(L("غامق", "Dark"), app.theme == "dark") {
                    if (app.theme != "dark") app.toggleTheme()
                }
                ChoiceChip(L("فاتح", "Light"), app.theme == "light") {
                    if (app.theme != "light") app.toggleTheme()
                }
            }

            SettingsLabel(L("اللغة", "Language"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(L("عربي", "Arabic"), app.lang == "ar") {
                    if (app.lang != "ar") app.toggleLang()
                }
                ChoiceChip(L("English", "English"), app.lang == "en") {
                    if (app.lang != "en") app.toggleLang()
                }
            }

            SettingsLabel(L("لون التطبيق", "App colour"))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (a in PRESETS.take(4)) Swatch(app, a, pal.light)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (a in PRESETS.drop(4)) Swatch(app, a, pal.light)
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFF3B30),
                                    Color(0xFFFFD60A),
                                    Color(0xFF34C759),
                                    Color(0xFF32ADE6),
                                    Color(0xFF0A84FF),
                                    Color(0xFFBF5AF2),
                                    Color(0xFFFF3B30)
                                )
                            )
                        )
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        app.applyAccent(Accent(it, 84f, 60f))
                    },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = pal.a1,
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SettingsLabel(L("حسابك", "Your account"))
            SettingsRow(
                title = L("الملف الشخصي", "Profile"),
                sub = L("اسمك وصورتك وأرشيف الشهور", "Your name, photo and the month archive")
            ) {
                app.sheet = ""
                app.screen = "profile"
            }

            SettingsLabel(L("البيانات", "Data"))
            SettingsRow(
                title = L("رابط البيانات", "Data link"),
                sub = L("غيّر رابط الاتصال بالشيت", "Change the sheet link")
            ) {
                app.sheet = ""
                app.screen = "setup"
            }

            Spacer(Modifier.height(14.dp))
            PrimaryButton(L("تم", "Done"), Modifier.fillMaxWidth()) { app.sheet = "" }
        }
    }
}

@Composable
private fun SettingsRow(title: String, sub: String, onClick: () -> Unit) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(pal.soft)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = pal.ink3, fontSize = 12.sp)
        }
        Text("›", color = pal.ink3, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveSheet(app: AppState) {
    val pal = LocalPal.current
    val months = app.archivedMonths()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { app.sheet = "" },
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
            Text(L("الأرشيف", "Archive"), color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                L("كل شهر خلص بيتحفظ هنا، دوس على الشهر تفتح سجله.", "Every finished month is kept here. Tap a month to open its log."),
                color = pal.ink3,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(4.dp))
            if (months.isEmpty()) {
                Text(
                    L("لسه مفيش شهر خلص من وأنا شغال. أول ما شهر يخلص هيتحفظ هنا لوحده.", "No month has finished yet. The first finished month is saved here automatically."),
                    color = pal.ink2,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            } else {
                for (m in months) {
                    SettingsRow(title = m, sub = L("افتح السجل", "Open the log")) { app.openArchiveMonth(m) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccentSheet(app: AppState) {
    val pal = LocalPal.current
    var hue by remember { mutableStateOf(app.accent.h) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { app.sheet = "" },
        sheetState = sheetState,
        containerColor = pal.card,
        contentColor = pal.ink,
        dragHandle = { SheetGrab() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(L("لون التطبيق", "App colour"), color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            NoteText(
                L(
                    "اختار لون جاهز، أو حرّك المؤشر لأي درجة انت عاوزها.",
                    "Pick a ready colour, or drag the slider to any shade you want."
                )
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (a in PRESETS.take(4)) Swatch(app, a, pal.light)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (a in PRESETS.drop(4)) Swatch(app, a, pal.light)
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFF3B30),
                                    Color(0xFFFFD60A),
                                    Color(0xFF34C759),
                                    Color(0xFF32ADE6),
                                    Color(0xFF0A84FF),
                                    Color(0xFFBF5AF2),
                                    Color(0xFFFF3B30)
                                )
                            )
                        )
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        app.applyAccent(Accent(it, 84f, 60f))
                    },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = pal.a1,
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(6.dp))
            PrimaryButton(L("تم", "Done"), Modifier.fillMaxWidth()) { app.sheet = "" }
        }
    }
}

@Composable
private fun Swatch(app: AppState, a: Accent, light: Boolean) {
    val pal = LocalPal.current
    val selected = Math.abs(a.h - app.accent.h) < 2f && Math.abs(a.l - app.accent.l) < 2f
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(swatchColor(a, light))
            .border(2.dp, if (selected) pal.ink else pal.hair, CircleShape)
            .clickable { app.applyAccent(a) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySheet(app: AppState) {
    val pal = LocalPal.current
    val t = app.dayTarget
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = { app.sheet = "" },
        sheetState = sheetState,
        containerColor = pal.card,
        contentColor = pal.ink,
        dragHandle = { SheetGrab() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(t.label, color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            NoteText(
                if (t.on) {
                    L(
                        "مفيش حضور ولا انصراف مسجلين في اليوم ده. تحبه يبقى اجازة؟",
                        "No check-in or check-out on this day. Mark it a vacation?"
                    )
                } else {
                    L("اليوم ده مسجل «اجازه». تحب ترجع الاجازة؟", "This day is marked a vacation. Bring it back?")
                }
            )
            if (note.isNotBlank()) Text(note, color = pal.bad, fontSize = 12.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(L("إلغاء", "Cancel"), Modifier.weight(1f)) { app.sheet = "" }
                PrimaryButton(
                    if (t.on) L("اعتبرها اجازة", "Mark as vacation") else L("شيل الاجازة", "Remove vacation"),
                    Modifier.weight(1.35f)
                ) { app.applyDay() }
            }
        }
    }
}
