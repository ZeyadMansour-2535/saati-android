package com.zeyad.saati.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal

@Composable
fun SetupScreen(app: AppState) {
    val pal = LocalPal.current
    var text by remember { mutableStateOf(app.url) }

    Column(Modifier.fillMaxSize()) {
        AppBar(title = L("ساعاتي", "Saati"))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CardBox(padding = 20.dp) {
                Text(
                    L("رابط البيانات", "Data link"),
                    color = pal.ink,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                NoteText(
                    if (app.url.isBlank()) {
                        L(
                            "الصق رابط الـ Web app بتاع الشيت مرة واحدة. الرابط بيتحفظ على الموبايل ده بس، ومش بيترفع على أي مكان.",
                            "Paste the sheet Web app link once. It is saved on this phone only and is never uploaded anywhere."
                        )
                    } else {
                        L(
                            "الرابط محفوظ على الموبايل ده بس. تقدر تغيّره أو تمسحه من هنا في أي وقت.",
                            "The link is saved on this phone only. You can change or clear it here any time."
                        )
                    },
                    align = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                FieldLabel(L("الرابط (بينتهي بـ /exec)", "Link (ends with /exec)"))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "https://script.google.com/macros/s/.../exec",
                                color = pal.ph,
                                fontSize = 14.sp
                            )
                        },
                        textStyle = TextStyle(color = pal.ink, fontSize = 15.sp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Done
                        ),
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
                if (app.setupErr.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(app.setupErr, color = pal.bad, fontSize = 12.5.sp, lineHeight = 20.sp)
                }
            }

            Hair()
            PrimaryButton(L("احفظ و اربط", "Save and connect"), Modifier.fillMaxWidth()) {
                val v = text.trim()
                val ok = Regex("^https://script\\.google\\.com/macros/s/[A-Za-z0-9_-]+/exec$").matches(v)
                if (!ok) {
                    app.setupErr = L(
                        "الرابط لازم يبدأ بـ https://script.google.com/macros/s/ وينتهي بـ /exec",
                        "The link must start with https://script.google.com/macros/s/ and end with /exec"
                    )
                } else {
                    app.setupErr = ""
                    app.saveUrl(v)
                    app.toast(L("بجرّب الرابط...", "Testing the link..."))
                    app.screen = "main"
                    app.load()
                }
            }
            if (app.url.isNotBlank()) {
                GhostButton(L("امسح الرابط من الجهاز", "Clear the link from this phone"), Modifier.fillMaxWidth()) {
                    text = ""
                    app.clearUrl()
                    app.toast(L("اتمسح من الجهاز", "Removed from this phone"))
                }
            }
            NoteText(
                L(
                    "لو مسحت الرابط التطبيق بيرجع للشاشة دي.",
                    "If you clear the link the app comes back to this screen."
                ),
                align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
