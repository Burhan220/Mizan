package com.mizan.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val MizanGreen = Color(0xFF185A37)
val MizanGold = Color(0xFFD4AF37)

private val Scheme = lightColorScheme(
    primary = MizanGreen,
    onPrimary = Color.White,
    secondary = MizanGold,
    onSecondary = Color(0xFF1E293B),
    background = Color(0xFFF3F4F6),
    onBackground = Color(0xFF1E293B),
    surface = Color.White,
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFE6EEE9),
    onSurfaceVariant = Color(0xFF334155),
    error = Color(0xFFDC2626)
)

@Composable
fun MizanTheme(content: @Composable () -> Unit) {
    // الواجهة عربية: اتجاه من اليمين إلى اليسار دائماً
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = Scheme, content = content)
    }
}
