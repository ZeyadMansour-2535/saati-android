package com.zeyad.saati.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import java.io.File

@Composable
fun ProfileScreen(app: AppState) {
    val pal = LocalPal.current
    val ctx = LocalContext.current

    var fn by remember { mutableStateOf(app.firstName) }
    var ln by remember { mutableStateOf(app.familyName) }
    var ph by remember { mutableStateOf(app.phone) }
    var showPh by remember { mutableStateOf(app.showPhone) }
    var avatarPath by remember { mutableStateOf(app.avatar) }
    var openField by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            try {
                val dir = File(ctx.filesDir, "avatar")
                if (!dir.exists()) dir.mkdirs()
                val out = File(dir, "me.jpg")
                ctx.contentResolver.openInputStream(uri)?.use { input ->
                    out.outputStream().use { output -> input.copyTo(output) }
                }
                avatarPath = out.absolutePath
                app.updateAvatar(out.absolutePath)
                app.toast(L("الصورة اتغيّرت", "Photo updated"))
            } catch (e: Exception) {
                app.toast(L("مش قادر أحفظ الصورة", "Could not save the photo"))
            }
        }
    }

    fun save() {
        app.saveProfile(fn, ln, ph, showPh)
        app.toast(L("اتحفظ", "Saved"))
    }

    Column(Modifier.fillMaxSize()) {
        AppBar(
            title = L("الملف الشخصي", "Profile"),
            onBack = { app.goBack() },
            actions = {
                Text(
                    L("حفظ", "Save"),
                    color = pal.a1,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { save() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 24.dp)
        ) {
            // الهيدر: الصورة والاسم
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Avatar(app, avatarPath, 62)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(pal.toastBg)
                            .border(1.dp, pal.line2, CircleShape)
                            .clickable {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        KindIcon("palette", pal.ink2)
                    }
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        app.fullName().ifBlank { L("من غير اسم", "No name") },
                        color = pal.ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (app.showPhone && app.phone.isNotBlank()) {
                        Text(app.phone, color = pal.ink3, fontSize = 12.sp)
                    }
                }
                Text(
                    L("تعديل", "Edit"),
                    color = pal.a1,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { openField = if (openField == "fn") "" else "fn" }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            SettingsLabel(L("بياناتك", "Your details"))
            GroupCard {
                ListRow(
                    icon = { IconTile("person", pal.a1, pal.aSoftBg) },
                    title = L("الاسم الأول", "First name"),
                    value = fn.ifBlank { L("مش متسجل", "Not set") },
                    opened = openField == "fn"
                ) { openField = if (openField == "fn") "" else "fn" }
                if (openField == "fn") {
                    ProfField(fn, { fn = it }, Modifier.padding(start = 45.dp, end = 3.dp, bottom = 10.dp))
                }
                RowDivider()
                ListRow(
                    icon = { IconTile("person", pal.a1, pal.aSoftBg) },
                    title = L("اسم العائلة", "Family name"),
                    value = ln.ifBlank { L("مش متسجل", "Not set") },
                    opened = openField == "ln"
                ) { openField = if (openField == "ln") "" else "ln" }
                if (openField == "ln") {
                    ProfField(ln, { ln = it }, Modifier.padding(start = 45.dp, end = 3.dp, bottom = 10.dp))
                }
                RowDivider()
                ListRow(
                    icon = { IconTile("refresh", pal.a1, pal.aSoftBg) },
                    title = L("رقم الموبايل", "Phone"),
                    sub = L("اختياري", "Optional"),
                    value = ph.ifBlank { "—" },
                    opened = openField == "ph"
                ) { openField = if (openField == "ph") "" else "ph" }
                if (openField == "ph") {
                    ProfField(
                        ph,
                        { ph = it },
                        Modifier.padding(start = 45.dp, end = 3.dp, bottom = 10.dp),
                        KeyboardType.Phone
                    )
                }
                RowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            L("إظهار الرقم في الملف", "Show the number on the profile"),
                            color = pal.ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Switch(
                        checked = showPh,
                        onCheckedChange = { showPh = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = pal.btnInk,
                            checkedTrackColor = pal.a1,
                            uncheckedThumbColor = pal.ink3,
                            uncheckedTrackColor = pal.track
                        )
                    )
                }
            }

            SettingsLabel(L("الصورة الشخصية", "Profile photo"))
            GroupCard {
                ListRow(
                    icon = { Avatar(app, avatarPath, 34) },
                    title = if (avatarPath.isBlank()) L("حط صورتك", "Add your photo") else L("صورة شخصية", "Photo set"),
                    sub = if (avatarPath.isBlank()) {
                        L("بتظهر مكان الحروف الأول", "Shown instead of your initials")
                    } else {
                        L("تقدر تغيّرها أو تشيلها", "You can change or remove it")
                    },
                    value = L("تغيير", "Change")
                ) {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                if (avatarPath.isNotBlank()) {
                    RowDivider()
                    ListRow(
                        icon = { IconTile("refresh", pal.bad, pal.soft) },
                        title = L("شيل الصورة", "Remove photo"),
                        chevron = false
                    ) {
                        app.clearAvatar()
                        avatarPath = ""
                        app.toast(L("الصورة اتشالت", "Photo removed"))
                    }
                }
            }

            SettingsLabel(L("الأرشيف", "Archive"))
            val months = app.archivedMonths()
            if (months.isEmpty()) {
                NoteText(
                    L(
                        "لسه مفيش شهر خلص من وأنا شغال. أول ما شهر يخلص هيتحفظ هنا لوحده.",
                        "No month has finished yet. The first finished month is saved here automatically."
                    )
                )
            } else {
                GroupCard {
                    months.forEachIndexed { i, m ->
                        if (i > 0) RowDivider()
                        val hrs = app.archivedHours(m)
                        ListRow(
                            icon = { IconTile("refresh", pal.ink3, pal.soft) },
                            title = m,
                            value = if (hrs.isBlank()) "" else app.show(hrs) + " " + L("ساعة", "hours")
                        ) { app.openArchiveMonth(m) }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            NoteText(
                L(
                    "الصورة والاسم بيتحفظوا على موبايلك بس.",
                    "Your photo and name are saved on your phone only."
                )
            )
        }
    }
}

@Composable
fun Avatar(app: AppState, path: String, size: Int) {
    val pal = LocalPal.current
    val bmp = remember(path) {
        if (path.isBlank()) null else try {
            BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            null
        }
    }
    val initials = (app.firstName.trim().take(1) + app.familyName.trim().take(1)).ifBlank { "؟" }
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (bmp == null) pal.aSoftBg else pal.soft)
            .border(1.dp, pal.hair, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                initials,
                color = pal.a1,
                fontSize = (size / 2.9).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun ProfField(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboard: KeyboardType = KeyboardType.Text
) {
    val pal = LocalPal.current
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(color = pal.ink, fontSize = 15.sp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = pal.a1,
            unfocusedBorderColor = pal.line2,
            cursorColor = pal.a1,
            focusedContainerColor = pal.soft,
            unfocusedContainerColor = pal.soft
        ),
        modifier = modifier.fillMaxWidth()
    )
}
