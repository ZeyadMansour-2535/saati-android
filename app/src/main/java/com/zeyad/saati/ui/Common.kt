package com.zeyad.saati.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import kotlinx.coroutines.delay

@Composable
fun CardBox(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(pal.card)
            .border(1.dp, borderColor ?: pal.hair, RoundedCornerShape(20.dp))
            .padding(padding),
        content = content
    )
}

@Composable
fun AppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val pal = LocalPal.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = null,
                        tint = pal.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
            }
            Column {
                Text(title, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, color = pal.ink3, fontSize = 11.sp, lineHeight = 13.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            actions()
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(pal.hair))
    }
}

/** زرارين ملف الشهر: تنزيل (أساسي) ومشاركة (شفاف) — نفس الشكل في كل مكان */
@Composable
fun PdfButtons(app: AppState, month: String, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PrimaryButton(
            L("نزّل PDF", "Download PDF"),
            Modifier.weight(1.35f)
        ) { app.downloadPdf(month) }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, pal.hair, RoundedCornerShape(20.dp))
                .clickable { app.sharePdf(month) },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Share,
                contentDescription = null,
                tint = pal.ink,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                L("شارك PDF", "Share PDF"),
                color = pal.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun IconBtn(onClick: () -> Unit, content: @Composable () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = Modifier.size(36.dp).clip(CircleShape).border(1.dp, pal.hair, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun ThemeBtn(app: AppState) {
    val pal = LocalPal.current
    IconBtn(onClick = { app.toggleTheme() }) {
        Canvas(Modifier.size(19.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.23f
            if (pal.light) {
                val outer = Path().apply {
                    addOval(Rect(center = Offset(cx, cy), radius = r * 1.15f))
                }
                val inner = Path().apply {
                    addOval(Rect(center = Offset(cx + r * 0.55f, cy - r * 0.45f), radius = r * 1.02f))
                }
                val moon = Path().apply {
                    op(outer, inner, PathOperation.Difference)
                }
                drawPath(moon, color = pal.ink2)
            } else {
                drawCircle(color = pal.ink2, radius = r * 0.62f, center = Offset(cx, cy))
                val long = r * 1.42f
                val short = r * 0.30f
                val step = (Math.PI / 4).toFloat()
                for (i in 0 until 8) {
                    val a = step * i
                    val dx = kotlin.math.cos(a.toDouble()).toFloat()
                    val dy = kotlin.math.sin(a.toDouble()).toFloat()
                    drawLine(
                        color = pal.ink2,
                        start = Offset(cx + dx * long, cy + dy * long),
                        end = Offset(cx + dx * short, cy + dy * short),
                        strokeWidth = size.minDimension * 0.09f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/** شارة «ضبل» جنب اليوم */
@Composable
fun DoubleTag() {
    val pal = LocalPal.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(pal.soft)
            .border(1.dp, pal.a1.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            .padding(horizontal = 7.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            L("ضبل", "Double"),
            color = pal.a1,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun GearBtn(app: AppState) {
    val pal = LocalPal.current
    IconBtn(onClick = { app.openSheet("settings") }) {
        Icon(
            Icons.Filled.Settings,
            contentDescription = null,
            tint = pal.ink2,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun EyeBtn(app: AppState) {
    val pal = LocalPal.current
    IconBtn(onClick = { app.toggleHide() }) {
        Canvas(Modifier.size(19.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val stroke = size.minDimension * 0.085f
            val path = Path().apply {
                moveTo(w * 0.08f, cy)
                cubicTo(w * 0.28f, cy - h * 0.30f, w * 0.72f, cy - h * 0.30f, w * 0.92f, cy)
                cubicTo(w * 0.72f, cy + h * 0.30f, w * 0.28f, cy + h * 0.30f, w * 0.08f, cy)
                close()
            }
            drawPath(path, color = pal.ink2, style = Stroke(width = stroke))
            drawCircle(color = pal.ink2, radius = size.minDimension * 0.10f, center = Offset(cx, cy))
            if (app.hideNumbers) {
                drawLine(
                    color = pal.ink2,
                    start = Offset(w * 0.12f, h * 0.86f),
                    end = Offset(w * 0.88f, h * 0.14f),
                    strokeWidth = stroke * 1.15f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun LangBtn(app: AppState) {
    val pal = LocalPal.current
    IconBtn(onClick = { app.toggleLang() }) {
        Text(
            if (app.lang == "en") "ع" else "EN",
            color = pal.ink2,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun AccentBtn(app: AppState) {
    val pal = LocalPal.current
    IconBtn(onClick = { app.openSheet("accent") }) {
        Box(Modifier.size(16.dp).clip(CircleShape).background(pal.a1))
    }
}

@Composable
fun RefreshBtn(app: AppState) {
    val pal = LocalPal.current
    IconBtn(onClick = { app.load() }) {
        if (app.loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = pal.ink2
            )
        } else {
            Icon(Icons.Filled.Refresh, contentDescription = null, tint = pal.ink2, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
fun Pill(text: String, onClick: (() -> Unit)? = null) {
    val pal = LocalPal.current
    val shape = RoundedCornerShape(999.dp)
    val base = Modifier
        .clip(shape)
        .border(1.dp, pal.hair, shape)
        .padding(horizontal = 12.dp, vertical = 5.dp)
    Box(modifier = if (onClick != null) base.clickable { onClick() } else base) {
        Text(text, color = pal.ink2, fontSize = 13.sp, maxLines = 1)
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(pal.a1, pal.a2)))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = pal.btnInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, pal.hair, RoundedCornerShape(20.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = pal.ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
    }
}

@Composable
fun Eyebrow(text: String, dot: Color) {
    val pal = LocalPal.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(6.dp))
        Text(text, color = pal.ink3, fontSize = 11.5.sp, letterSpacing = 0.9.sp)
    }
}

@Composable
fun NoteText(text: String, modifier: Modifier = Modifier, color: Color? = null, align: TextAlign? = null) {
    val pal = LocalPal.current
    Text(
        text,
        color = color ?: pal.ink3,
        fontSize = 12.5.sp,
        lineHeight = 21.sp,
        textAlign = align,
        modifier = modifier
    )
}

@Composable
fun Hair() {
    val pal = LocalPal.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(pal.hair))
}

@Composable
fun StatCard(k: String, v: String, unit: String, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(k, color = pal.ink3, fontSize = 12.sp, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(v, color = pal.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Spacer(Modifier.width(4.dp))
            Text(unit, color = pal.ink2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

@Composable
fun ToastHost(app: AppState) {
    val pal = LocalPal.current
    LaunchedEffect(app.toastId) {
        if (app.toastMsg.isNotBlank()) {
            delay(if (app.toastMsg.length > 40) 5200 else 2800)
            app.clearToast()
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = app.toastMsg.isNotBlank(),
            enter = fadeIn(tween(180)) + slideInVertically(tween(240)) { it / 2 },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 24.dp, end = 24.dp, bottom = 96.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(pal.toastBg)
                    .border(1.dp, pal.hair, RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(app.toastMsg, color = pal.ink, fontSize = 13.5.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun AddIcon(color: Color, size: Dp = 18.dp) {
    Icon(Icons.Filled.Add, contentDescription = null, tint = color, modifier = Modifier.size(size))
}

@Composable
fun CheckIcon(color: Color, size: Dp = 14.dp) {
    Icon(Icons.Filled.Check, contentDescription = null, tint = color, modifier = Modifier.size(size))
}

@Composable
fun EmptyBox(text: String) {
    val pal = LocalPal.current
    Box(
        Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = pal.ink3, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 24.sp)
    }
}

@Composable
fun FieldLabel(text: String) {
    val pal = LocalPal.current
    Text(
        text,
        color = pal.ink3,
        fontSize = 12.sp,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}
