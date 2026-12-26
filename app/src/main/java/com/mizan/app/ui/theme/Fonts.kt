package com.mizan.app.ui.theme

import android.content.Context
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

data class FontOption(val id: String, val label: String, val regular: String?, val bold: String?)

/**
 * الخطوط تُقرأ من app/src/main/assets/fonts/ — إن لم يوجد الملف يُستخدم خط النظام دون أي خطأ.
 */
object Fonts {
    val all = listOf(
        FontOption("system", "خط النظام", null, null),
        FontOption("tajawal", "تجوال (Tajawal)", "Tajawal-Regular.ttf", "Tajawal-Bold.ttf"),
        FontOption("almarai", "المراعي (Almarai)", "Almarai-Regular.ttf", "Almarai-Bold.ttf"),
        FontOption("plex", "IBM Plex Sans Arabic", "IBMPlexSansArabic-Regular.ttf", "IBMPlexSansArabic-Bold.ttf")
    )

    private fun exists(context: Context, name: String): Boolean {
        return try {
            context.assets.open("fonts/" + name).close()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun available(context: Context): List<FontOption> {
        return all.filter { o ->
            val r = o.regular
            r == null || exists(context, r)
        }
    }

    fun family(context: Context, id: String): FontFamily {
        val o = all.firstOrNull { it.id == id } ?: return FontFamily.Default
        val reg = o.regular ?: return FontFamily.Default
        if (!exists(context, reg)) return FontFamily.Default
        val fonts = mutableListOf(Font(context.assets, "fonts/" + reg, FontWeight.Normal))
        val bold = o.bold
        if (bold != null && exists(context, bold)) {
            fonts.add(Font(context.assets, "fonts/" + bold, FontWeight.Bold))
        }
        return FontFamily(fonts)
    }
}
