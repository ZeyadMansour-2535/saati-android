package com.zeyad.saati

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * اللغة الحالية. مخزّنة كـ Compose state عشان أي شاشة بتستخدم L()
 * تترسم تاني لوحدها لما اللغة تتغيّر — من غير ما نمرّر اللغة لكل حاجة.
 */
object Lang {
    var en by mutableStateOf(false)
}

fun L(ar: String, en: String): String = if (Lang.en) en else ar

data class Accent(val h: Float = 217f, val s: Float = 92f, val l: Float = 60f)

data class Pal(
    val bg: Color,
    val card: Color,
    val hair: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val a1: Color,
    val a2: Color,
    val btnInk: Color,
    val track: Color,
    val soft: Color,
    val ph: Color,
    val bad: Color,
    val warn: Color,
    val g1: Color,
    val g2: Color,
    val g3: Color,
    val glow: Color,
    val aSoftBg: Color,
    val toastBg: Color,
    val backdrop: Color,
    val line2: Color,
    val sh1: Color,
    val sh2: Color,
    val light: Boolean
)

val LocalPal = staticCompositionLocalOf { palette(false, Accent()) }

fun hsl(h: Float, s: Float, l: Float): Color {
    val hh = ((h % 360f) + 360f) % 360f
    val ss = (s / 100f).coerceIn(0f, 1f)
    val ll = (l / 100f).coerceIn(0f, 1f)
    val c = (1f - abs(2f * ll - 1f)) * ss
    val x = c * (1f - abs((hh / 60f) % 2f - 1f))
    val m = ll - c / 2f
    var r = 0f
    var g = 0f
    var b = 0f
    when {
        hh < 60f -> { r = c; g = x }
        hh < 120f -> { r = x; g = c }
        hh < 180f -> { g = c; b = x }
        hh < 240f -> { g = x; b = c }
        hh < 300f -> { r = x; b = c }
        else -> { r = c; b = x }
    }
    return Color(
        (r + m).coerceIn(0f, 1f),
        (g + m).coerceIn(0f, 1f),
        (b + m).coerceIn(0f, 1f)
    )
}

fun lum(c: Color): Double {
    fun f(v: Float): Double {
        val x = v.toDouble()
        return if (x <= 0.03928) x / 12.92 else ((x + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * f(c.red) + 0.7152 * f(c.green) + 0.0722 * f(c.blue)
}

fun darkenTo(h: Float, s: Float, l: Float, maxLum: Double): Color {
    var v = l
    var c = hsl(h, s, v)
    while (lum(c) > maxLum && v > 14f) {
        v -= 2f
        c = hsl(h, s, v)
    }
    return c
}

fun palette(light: Boolean, acc: Accent): Pal {
    val fillL = if (light) min(acc.l, 58f) else acc.l
    val fill = hsl(acc.h, acc.s, fillL)
    val end = hsl(acc.h, acc.s, min(88f, fillL + 11f))
    val deep = darkenTo(acc.h, max(acc.s, 60f), min(fillL, 46f), 0.13)
    val btnInk = if (lum(end) > 0.42 || lum(fill) > 0.5) Color(0xFF08243F) else Color.White
    val a1 = if (light) deep else fill
    val g1 = if (light) deep else hsl(acc.h, acc.s, max(18f, fillL - 9f))
    val softBg = if (light) {
        hsl(acc.h, min(96f, max(70f, acc.s)), 93f)
    } else {
        Color(fill.red, fill.green, fill.blue, 0.12f)
    }
    val glow = Color(fill.red, fill.green, fill.blue, if (light) 0.22f else 0.28f)

    return if (light) {
        Pal(
            bg = Color(0xFFF3F4F5),
            card = Color.White,
            hair = Color(0x1709090B),
            ink = Color(0xFF0B0B0C),
            ink2 = Color(0xFF52525B),
            ink3 = Color(0xFF6B7280),
            a1 = a1,
            a2 = end,
            btnInk = btnInk,
            track = Color(0xFFE4E4E7),
            soft = Color(0x0D09090B),
            ph = Color(0xFF9CA3AF),
            bad = Color(0xFFDC2626),
            warn = Color(0xFFB45309),
            g1 = g1,
            g2 = fill,
            g3 = end,
            glow = glow,
            aSoftBg = softBg,
            toastBg = Color.White,
            backdrop = Color(0x5909090B),
            line2 = Color(0xFFD4D4D8),
            sh1 = Color(0xFFE7E8EA),
            sh2 = Color(0xFFF5F6F7),
            light = true
        )
    } else {
        Pal(
            bg = Color(0xFF0A0A0B),
            card = Color(0xFF141416),
            hair = Color(0x12FFFFFF),
            ink = Color(0xFFFAFAFA),
            ink2 = Color(0xFFA1A1AA),
            ink3 = Color(0xFF71717A),
            a1 = a1,
            a2 = end,
            btnInk = btnInk,
            track = Color(0xFF1C1C1F),
            soft = Color(0x05FFFFFF),
            ph = Color(0xFF52525B),
            bad = Color(0xFFF87171),
            warn = Color(0xFFFBBF24),
            g1 = g1,
            g2 = fill,
            g3 = end,
            glow = glow,
            aSoftBg = softBg,
            toastBg = Color(0xFF17171A),
            backdrop = Color(0x99000000),
            line2 = Color(0xFF3F3F46),
            sh1 = Color(0xFF16161A),
            sh2 = Color(0xFF24242A),
            light = false
        )
    }
}

/** المحايد (فحمي) — لون الهوية الجديد وبيبقى متاح زي أي لون تاني */
val NEUTRAL = Accent(220f, 9f, 46f)

val PRESETS = listOf(
    NEUTRAL,
    Accent(217f, 92f, 60f),
    Accent(160f, 84f, 52f),
    Accent(203f, 92f, 78f),
    Accent(262f, 83f, 66f),
    Accent(43f, 90f, 55f),
    Accent(346f, 84f, 62f),
    Accent(174f, 72f, 45f)
)

fun swatchColor(a: Accent, light: Boolean): Color =
    hsl(a.h, a.s, if (light) min(a.l, 58f) else a.l)
