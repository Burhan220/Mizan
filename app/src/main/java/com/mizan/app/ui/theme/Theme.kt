package com.mizan.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat

val MizanGreen = Color(0xFF185A37)
val MizanGold = Color(0xFFD4AF37)

private fun typographyFor(family: FontFamily): Typography {
    val b = Typography()
    return Typography(
        displayLarge = b.displayLarge.copy(fontFamily = family),
        displayMedium = b.displayMedium.copy(fontFamily = family),
        displaySmall = b.displaySmall.copy(fontFamily = family),
        headlineLarge = b.headlineLarge.copy(fontFamily = family),
        headlineMedium = b.headlineMedium.copy(fontFamily = family),
        headlineSmall = b.headlineSmall.copy(fontFamily = family),
        titleLarge = b.titleLarge.copy(fontFamily = family),
        titleMedium = b.titleMedium.copy(fontFamily = family),
        titleSmall = b.titleSmall.copy(fontFamily = family),
        bodyLarge = b.bodyLarge.copy(fontFamily = family),
        bodyMedium = b.bodyMedium.copy(fontFamily = family),
        bodySmall = b.bodySmall.copy(fontFamily = family),
        labelLarge = b.labelLarge.copy(fontFamily = family),
        labelMedium = b.labelMedium.copy(fontFamily = family),
        labelSmall = b.labelSmall.copy(fontFamily = family)
    )
}

@Composable
fun MizanTheme(paletteId: String, fontId: String, fontScale: Float, content: @Composable () -> Unit) {
    val p = Palettes.get(paletteId)
    val context = LocalContext.current
    val family = remember(fontId) { Fonts.family(context, fontId) }
    val typography = remember(family) { typographyFor(family) }

    val scheme = if (p.dark) {
        darkColorScheme(
            primary = p.primary, onPrimary = p.onPrimary,
            secondary = p.secondary, onSecondary = p.onSecondary,
            background = p.background, onBackground = p.onSurface,
            surface = p.surface, onSurface = p.onSurface,
            surfaceVariant = p.surfaceVariant, onSurfaceVariant = p.onSurfaceVariant,
            error = Color(0xFFFCA5A5)
        )
    } else {
        lightColorScheme(
            primary = p.primary, onPrimary = p.onPrimary,
            secondary = p.secondary, onSecondary = p.onSecondary,
            background = p.background, onBackground = p.onSurface,
            surface = p.surface, onSurface = p.onSurface,
            surfaceVariant = p.surfaceVariant, onSurfaceVariant = p.onSurfaceVariant,
            error = Color(0xFFDC2626)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = scheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    val d = LocalDensity.current
    // الواجهة عربية: اتجاه من اليمين إلى اليسار دائماً
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides Density(d.density, d.fontScale * fontScale)
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
