package com.mizan.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizan.app.R
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.ScreenHeader

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
    } catch (e: Exception) {
        "1.0"
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("حول التطبيق", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.icon_logo),
                contentDescription = null,
                modifier = Modifier.size(120.dp).clip(RoundedCornerShape(26.dp))
            )
            Text(
                "Mizan",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("ميزان — تطبيق المحاسبة الشخصية", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("الإصدار " + version, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))

            AppCard(Modifier.padding(top = 16.dp)) {
                Text("ما يقدّمه التطبيق", fontWeight = FontWeight.Bold)
                Text("• تسجيل المصروفات والدخل وربطها بحساباتك")
                Text("• متابعة الديون (لي وعليّ) والدفعات والمتبقي")
                Text("• أسعار العملات وتحويلها، مع إمكانية تثبيت سعر يدوي")
                Text("• ملخص شهري لرصيدك ودخلك ومصروفاتك بعملة تختارها")
                Text("• يعمل بدون إنترنت، وبياناتك محفوظة على جوالك فقط")
            }

            AppCard(Modifier.padding(top = 8.dp)) {
                Text(
                    "Designed & Developed by",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "BURHAN QALLA",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                "أسعار العملات الرسمية من open.er-api.com وقد تختلف عن سعر السوق، لذلك يمكنك تثبيت سعرك الخاص.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
