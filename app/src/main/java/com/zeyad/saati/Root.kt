package com.zeyad.saati

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.zeyad.saati.ui.AccentSheet
import com.zeyad.saati.ui.BottomNav
import com.zeyad.saati.ui.DaySheet
import com.zeyad.saati.ui.DaysScreen
import com.zeyad.saati.ui.DetailsScreen
import com.zeyad.saati.ui.DoneScreen
import com.zeyad.saati.ui.MainScreen
import com.zeyad.saati.ui.ArchiveScreen
import com.zeyad.saati.ui.MonthScreen
import com.zeyad.saati.ui.RevenueScreen
import com.zeyad.saati.ui.RevenueSheet
import com.zeyad.saati.ui.MonthsSheet
import com.zeyad.saati.ui.ProfileScreen
import com.zeyad.saati.ui.ArchiveSheet
import com.zeyad.saati.ui.SettingsSheet
import com.zeyad.saati.ui.SetupScreen
import com.zeyad.saati.ui.ShiftSheet
import com.zeyad.saati.ui.TaskSheet
import com.zeyad.saati.ui.TasksScreen
import com.zeyad.saati.ui.ToastHost

@Composable
fun SaatiRoot(app: AppState) {
    val light = app.theme == "light"
    val pal = palette(light, app.accent)
    val dir = if (Lang.en) LayoutDirection.Ltr else LayoutDirection.Rtl
    val scheme = if (light) {
        lightColorScheme(
            primary = pal.a1,
            onPrimary = pal.btnInk,
            background = pal.bg,
            onBackground = pal.ink,
            surface = pal.card,
            onSurface = pal.ink
        )
    } else {
        darkColorScheme(
            primary = pal.a1,
            onPrimary = pal.btnInk,
            background = pal.bg,
            onBackground = pal.ink,
            surface = pal.card,
            onSurface = pal.ink
        )
    }

    CompositionLocalProvider(LocalPal provides pal, LocalLayoutDirection provides dir) {
        MaterialTheme(colorScheme = scheme) {
            Box(Modifier.fillMaxSize().background(pal.bg)) {
                var entered by remember { mutableStateOf(false) }
                val enter by animateFloatAsState(
                    targetValue = if (entered) 1f else 0f,
                    animationSpec = tween(520, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                )
                LaunchedEffect(Unit) { entered = true }
                Column(
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars)
                        .imePadding()
                        .graphicsLayer {
                            alpha = enter
                            translationY = (1f - enter) * 26f
                        }
                ) {
                    Box(Modifier.weight(1f)) {
                    Crossfade(targetState = app.screen, animationSpec = tween(240)) { screen ->
                        when (screen) {
                            "details" -> DetailsScreen(app)
                            "tasks" -> TasksScreen(app)
                            "done" -> DoneScreen(app)
                            "days" -> DaysScreen(app)
                            "setup" -> SetupScreen(app)
                            "archive" -> ArchiveScreen(app)
                            "profile" -> ProfileScreen(app)
                            "month" -> MonthScreen(app)
                            "revenue" -> RevenueScreen(app)
                            else -> MainScreen(app)
                        }
                    }
                    }
                    if (app.sheet.isBlank() && app.screen in setOf("main", "month", "revenue", "profile")) {
                        BottomNav(app)
                    }
                }
                ToastHost(app)
            }

            when (app.sheet) {
                "task" -> TaskSheet(app)
                "shift" -> ShiftSheet(app)
                "accent" -> AccentSheet(app)
                "settings" -> SettingsSheet(app)
                "archive" -> ArchiveSheet(app)
                "months" -> MonthsSheet(app)
                "revenueDay" -> RevenueSheet(app)
                "day" -> DaySheet(app)
            }

            BackHandler(enabled = app.sheet.isBlank() && app.screen != "main") {
                app.goBack()
            }

            val ctx = LocalContext.current
            var asked by remember { mutableStateOf(false) }
            val permLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }
            LaunchedEffect(app.payload != null) {
                if (!asked && app.payload != null && Build.VERSION.SDK_INT >= 33 && !Reminders.canNotify(ctx)) {
                    asked = true
                    permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
}
