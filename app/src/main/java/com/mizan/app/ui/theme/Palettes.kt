package com.mizan.app.ui.theme

import androidx.compose.ui.graphics.Color

data class Palette(
    val id: String,
    val name: String,
    val dark: Boolean,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color = Color(0xFF1E293B),
    val onSurfaceVariant: Color = Color(0xFF334155),
    val onPrimary: Color = Color.White,
    val onSecondary: Color = Color(0xFF1E293B)
)

object Palettes {
    val all = listOf(
        Palette("navygold", "كحلي وذهبي (مثل الأيقونة)", false, Color(0xFF0F2A5C), Color(0xFFE8C25A), Color(0xFFF4F6FB), Color.White, Color(0xFFE3E8F5)),
        Palette("emerald", "زمردي", false, Color(0xFF185A37), Color(0xFFD4AF37), Color(0xFFF3F4F6), Color.White, Color(0xFFE6EEE9)),
        Palette("royal", "أزرق ملكي", false, Color(0xFF1E40AF), Color(0xFFF59E0B), Color(0xFFF1F5F9), Color.White, Color(0xFFE0E7FF)),
        Palette("purple", "بنفسجي", false, Color(0xFF6D28D9), Color(0xFFFBBF24), Color(0xFFF5F3FF), Color.White, Color(0xFFEDE9FE)),
        Palette("teal", "تركوازي", false, Color(0xFF0F766E), Color(0xFFF59E0B), Color(0xFFF0FDFA), Color.White, Color(0xFFCCFBF1)),
        Palette("sunset", "برتقالي دافئ", false, Color(0xFFC2410C), Color(0xFFFACC15), Color(0xFFFFF7ED), Color.White, Color(0xFFFFEDD5)),
        Palette("rose", "وردي", false, Color(0xFFBE185D), Color(0xFFFDE68A), Color(0xFFFFF1F2), Color.White, Color(0xFFFFE4E6)),
        Palette(
            "dark", "داكن", true, Color(0xFF4ADE80), Color(0xFFFACC15), Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155),
            onSurface = Color(0xFFF1F5F9), onSurfaceVariant = Color(0xFFCBD5E1), onPrimary = Color(0xFF052E16)
        )
    )

    fun get(id: String): Palette = all.firstOrNull { it.id == id } ?: all.first()
}
