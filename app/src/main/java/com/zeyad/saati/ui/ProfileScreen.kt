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

    Column(Modifier.fillMaxSize()) {
        AppBar(title = L("الملف الشخصي", "Profile"), onBack = { app.screen = "main" })
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // الصورة
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(app, avatarPath, 72)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        app.fullName().ifBlank { L("من غير اسم", "No name") },
                        color = pal.ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (app.showPhone && app.phone.isNotBlank()) {
                        Text(app.phone, color = pal.ink3, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(pal.soft)
                            .border(1.dp, pal.hair, RoundedCornerShape(999.dp))
                            .clickable {
                                picker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            L("اختار صورة", "Choose a photo"),
                            color = pal.ink2,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            CardBox {
                FieldLabel(L("الاسم الأول", "First name"))
                ProfField(fn, { fn = it })
                Spacer(Modifier.height(10.dp))
                FieldLabel(L("اسم العائلة", "Family name"))
                ProfField(ln, { ln = it })
                Spacer(Modifier.height(10.dp))
                FieldLabel(L("رقم الموبايل (اختياري)", "Phone (optional)"))
                ProfField(ph, { ph = it })
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            L("إظهار الرقم في الملف", "Show the number on the profile"),
                            color = pal.ink2,
                            fontSize = 13.sp
                        )
                    }
                    Switch(
                        checked = showPh,
                        onCheckedChange = { showPh = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = pal.btnInk,
                            checkedTrackColor = pal.a1,
                            uncheckedThumbColor = pal.ink3,
                            uncheckedTrackColor = pal.soft
                        )
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton(L("حفظ", "Save"), Modifier.fillMaxWidth()) {
                    app.saveProfile(fn, ln, ph, showPh)
                    app.toast(L("اتحفظ", "Saved"))
                }
            }

            // الأرشيف جوه الملف
            Text(
                L("الأرشيف", "Archive"),
                color = pal.ink3,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp
            )
            val months = app.archivedMonths()
            if (months.isEmpty()) {
                NoteText(
                    L(
                        "لسه مفيش شهر خلص من وأنا شغال. أول ما شهر يخلص هيتحفظ هنا لوحده.",
                        "No month has finished yet. The first finished month is saved here automatically."
                    )
                )
            } else {
                for (m in months) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(pal.card)
                            .border(1.dp, pal.hair, RoundedCornerShape(16.dp))
                            .clickable { app.openArchiveMonth(m) }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(m, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(L("افتح السجل ›", "Open the log ›"), color = pal.ink3, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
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
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(pal.soft)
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
                app.firstName.trim().take(1),
                color = pal.a1,
                fontSize = (size / 2.4).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun ProfField(value: String, onChange: (String) -> Unit) {
    val pal = LocalPal.current
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(color = pal.ink, fontSize = 15.sp),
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
}
