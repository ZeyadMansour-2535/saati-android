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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.Accent
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.PRESETS

/** خط رفيع للأيقونات الصغيرة جوه البلاطة */
@Composable
fun KindIcon(kind: String, tint: Color) {
    Canvas(Modifier.size(15.dp)) {
        val w = size.width
        val h = size.height
        val sw = 1.6f
        when (kind) {
            "moon" -> {
                drawCircle(tint, radius = w * 0.40f, center = Offset(w * 0.46f, h * 0.50f), style = Stroke(sw))
                drawCircle(Color(0x00000000), radius = w * 0.30f, center = Offset(w * 0.66f, h * 0.34f))
            }
            "globe" -> {
                drawCircle(tint, radius = w * 0.42f, center = Offset(w / 2f, h / 2f), style = Stroke(sw))
                drawLine(tint, Offset(w * 0.08f, h / 2f), Offset(w * 0.92f, h / 2f), strokeWidth = sw * 0.8f)
                drawOval(
                    tint,
                    topLeft = Offset(w * 0.32f, h * 0.08f),
                    size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.84f),
                    style = Stroke(sw * 0.8f)
                )
            }
            "palette" -> {
                drawCircle(tint, radius = w * 0.42f, center = Offset(w / 2f, h / 2f), style = Stroke(sw))
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.40f))
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.60f, h * 0.32f))
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.62f))
            }
            "list" -> {
                drawLine(tint, Offset(w * 0.14f, h * 0.30f), Offset(w * 0.86f, h * 0.30f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.70f), Offset(w * 0.60f, h * 0.70f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            "trash" -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.28f), Offset(w * 0.44f, h * 0.18f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.60f, h * 0.28f), Offset(w * 0.56f, h * 0.18f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                drawRect(tint, topLeft = Offset(w * 0.26f, h * 0.36f), size = androidx.compose.ui.geometry.Size(w * 0.48f, h * 0.44f), style = Stroke(sw))
            }
            "link" -> {
                drawLine(tint, Offset(w * 0.30f, h * 0.70f), Offset(w * 0.70f, h * 0.30f), strokeWidth = sw, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.30f, h * 0.70f), style = Stroke(sw))
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.70f, h * 0.30f), style = Stroke(sw))
            }
        }
    }
}

@Composable
fun IconTile(kind: String, tint: Color, bg: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        when (kind) {
            "person" -> Icon(Icons.Filled.Person, null, tint = tint, modifier = Modifier.size(17.dp))
            "refresh" -> Icon(Icons.Filled.Refresh, null, tint = tint, modifier = Modifier.size(16.dp))
            "phone" -> Icon(Icons.Filled.Phone, null, tint = tint, modifier = Modifier.size(15.dp))
            else -> KindIcon(kind, tint)
        }
    }
}

/** صف إعداد بشكل القائمة: أيقونة + عنوان + القيمة + سهم */
@Composable
fun ListRow(
    icon: @Composable () -> Unit,
    title: String,
    sub: String = "",
    value: String = "",
    valueSlot: (@Composable () -> Unit)? = null,
    opened: Boolean = false,
    chevron: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 3.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (sub.isNotBlank()) Text(sub, color = pal.ink3, fontSize = 11.5.sp)
        }
        if (valueSlot != null) valueSlot() else if (value.isNotBlank()) {
            Text(value, color = pal.ink2, fontSize = 12.5.sp, maxLines = 1)
        }
        if (chevron) {
            Text(
                "‹",
                color = pal.ph,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(start = 6.dp)
                    .rotate(if (opened) -90f else 0f)
            )
        }
    }
}

@Composable
fun GroupCard(content: @Composable () -> Unit) {
    val pal = LocalPal.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(18.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) { content() }
}

@Composable
fun RowDivider() {
    val pal = LocalPal.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(pal.hair)
    )
}

/** اختيار من اتنين بشكل شريحة جوه الصف */
@Composable
fun SegChoice(options: List<String>, selected: Int, onPick: (Int) -> Unit) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(pal.track)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .then(
                        if (on) Modifier.background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
                        else Modifier
                    )
                    .clickable { onPick(i) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    label,
                    color = if (on) pal.btnInk else pal.ink2,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(app: AppState) {
    val pal = LocalPal.current
    var hue by remember { mutableStateOf(app.accent.h) }
    var open by remember { mutableStateOf("") }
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
                .padding(horizontal = 16.dp)
                .padding(bottom = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(L("الإعدادات", "Settings"), color = pal.ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                Text(
                    L("تم", "Done"),
                    color = pal.a1,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { app.closeSheet() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            SettingsLabel(L("المظهر واللغة", "Appearance & language"))
            GroupCard {
                ListRow(
                    icon = { IconTile("moon", pal.a1, pal.aSoftBg) },
                    title = L("المظهر", "Appearance"),
                    value = if (app.theme == "dark") L("غامق", "Dark") else L("فاتح", "Light"),
                    opened = open == "theme"
                ) { open = if (open == "theme") "" else "theme" }
                if (open == "theme") {
                    Row(
                        Modifier.padding(start = 45.dp, end = 4.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChoiceChip(L("غامق", "Dark"), app.theme == "dark") {
                            if (app.theme != "dark") app.toggleTheme()
                        }
                        ChoiceChip(L("فاتح", "Light"), app.theme == "light") {
                            if (app.theme != "light") app.toggleTheme()
                        }
                    }
                }
                RowDivider()
                ListRow(
                    icon = { IconTile("globe", pal.a1, pal.aSoftBg) },
                    title = L("اللغة", "Language"),
                    value = if (app.lang == "ar") L("العربية", "Arabic") else "English",
                    opened = open == "lang"
                ) { open = if (open == "lang") "" else "lang" }
                if (open == "lang") {
                    Row(
                        Modifier.padding(start = 45.dp, end = 4.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChoiceChip(L("عربي", "Arabic"), app.lang == "ar") {
                            if (app.lang != "ar") app.toggleLang()
                        }
                        ChoiceChip("English", app.lang == "en") {
                            if (app.lang != "en") app.toggleLang()
                        }
                    }
                }
                RowDivider()
                ListRow(
                    icon = { IconTile("palette", pal.a1, pal.aSoftBg) },
                    title = L("لون التطبيق", "App colour"),
                    valueSlot = {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (a in PRESETS.take(4)) {
                                Box(
                                    Modifier
                                        .size(11.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(com.zeyad.saati.hsl(a.h, a.s, a.l))
                                )
                            }
                        }
                    },
                    opened = open == "color"
                ) { open = if (open == "color") "" else "color" }
                if (open == "color") {
                    Column(Modifier.padding(start = 45.dp, end = 4.dp, bottom = 12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (a in PRESETS.take(4)) Swatch(app, a, pal.light)
                        }
                        Spacer(Modifier.height(9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (a in PRESETS.drop(4)) Swatch(app, a, pal.light)
                        }
                        Spacer(Modifier.height(9.dp))
                        Box(Modifier.fillMaxWidth()) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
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
                    }
                }
            }

            SettingsLabel(L("حسابك", "Your account"))
            GroupCard {
                ListRow(
                    icon = { IconTile("person", pal.a1, pal.aSoftBg) },
                    title = L("الملف الشخصي", "Profile"),
                    sub = L("اسمك وصورتك وأرشيف الشهور", "Your name, photo and the month archive")
                ) { app.goScreen("profile") }
            }

            SettingsLabel(L("البيانات", "Data"))
            GroupCard {
                ListRow(
                    icon = { IconTile("link", pal.a1, pal.aSoftBg) },
                    title = L("رابط البيانات", "Data link"),
                    sub = L("غيّر رابط الاتصال بالشيت", "Change the sheet link")
                ) { app.resetTo("setup") }
                RowDivider()
                ListRow(
                    icon = { IconTile("refresh", pal.ink3, pal.soft) },
                    title = L("آخر تحديث", "Last update"),
                    value = com.zeyad.saati.orDash(app.payload?.updated),
                    chevron = false
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                L("ساعاتي · نسخة ", "Saati · version ") + com.zeyad.saati.BuildConfig.VERSION_NAME,
                color = pal.ph,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
