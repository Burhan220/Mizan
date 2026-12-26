package com.mizan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.ChipRowOf
import com.mizan.app.ui.components.ScreenHeader
import com.mizan.app.ui.components.SectionTitle
import com.mizan.app.ui.theme.Fonts
import com.mizan.app.ui.theme.Palettes
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun AppearanceScreen(vm: MainViewModel, onBack: () -> Unit) {
    val palette by vm.palette.collectAsState()
    val font by vm.fontId.collectAsState()
    val scale by vm.fontScale.collectAsState()
    val context = LocalContext.current
    val fonts = remember { Fonts.available(context) }
    val sizes = listOf("صغير" to 0.9f, "عادي" to 1.0f, "كبير" to 1.15f, "كبير جداً" to 1.3f)

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("المظهر والخط", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            // معاينة مباشرة
            AppCard {
                Text("معاينة", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("ميزان — Mizan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("١٢٣٤ — 1,234.50 YER", style = MaterialTheme.typography.titleMedium)
                Text("هذا نص تجريبي لمعاينة الخط والألوان وحجم الكتابة.", style = MaterialTheme.typography.bodyMedium)
            }

            SectionTitle("لون التطبيق")
            AppCard {
                for (p in Palettes.all) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { vm.setPalette(p.id) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(p.primary))
                        Box(Modifier.padding(start = 6.dp).size(28.dp).clip(CircleShape).background(p.secondary))
                        Text(p.name, modifier = Modifier.padding(start = 12.dp).weight(1f))
                        if (p.id == palette) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            SectionTitle("نوع الخط")
            AppCard {
                for (f in fonts) {
                    val family = remember(f.id) { Fonts.family(context, f.id) }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { vm.setFont(f.id) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(f.label + "  —  ميزان 123", fontFamily = family, modifier = Modifier.weight(1f))
                        if (f.id == font) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
                if (fonts.size <= 1) {
                    Text(
                        "لم تُضف ملفات الخطوط العربية بعد. شغّل سكربت get-fonts.sh ثم أعد بناء التطبيق (التعليمات في ملف CHANGES.md).",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            SectionTitle("حجم الكتابة")
            AppCard {
                ChipRowOf(sizes, { it.second == scale }, { it.first }) { vm.setFontScale(it.second) }
            }

            Button(
                onClick = {
                    vm.setPalette("navygold")
                    vm.setFont("tajawal")
                    vm.setFontScale(1.0f)
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            ) { Text("استرجاع الإعدادات الافتراضية") }
        }
    }
}
