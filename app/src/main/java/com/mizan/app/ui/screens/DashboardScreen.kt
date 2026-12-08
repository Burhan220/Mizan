package com.mizan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizan.app.di.AppModule
import com.mizan.app.navigation.Destinations
import com.mizan.app.ui.theme.Background
import com.mizan.app.ui.theme.Gold
import com.mizan.app.ui.theme.Navy
import com.mizan.app.ui.theme.NavyLight
import com.mizan.app.viewmodel.DashboardViewModel
import com.mizan.app.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val repo = AppModule.provideRepository(context)
    val vm: DashboardViewModel = viewModel(factory = ViewModelFactory(repo))
    val state by vm.state.collectAsState()
    val today = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("مرحباً بك في", color = Color(0xFF778198), fontSize = 13.sp)
                Text(
                    "ميزان",
                    color = Navy,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(today, color = Color(0xFF778198), fontSize = 12.sp)
            }
            Surface(
                color = Gold.copy(alpha = 0.18f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "إدارة أموالك بوضوح",
                    color = Navy,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            backgroundColor = Navy,
            elevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .background(Navy)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("صافي مركز الديون", color = Color(0xFFDCE3F0), fontSize = 14.sp)
                Text(
                    amount(state.netBalance),
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "المبالغ المستحقة لك مطروحاً منها المبالغ المستحقة عليك",
                    color = Color(0xFFCFD7E5),
                    fontSize = 11.sp
                )
                Surface(
                    color = Gold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        if (state.netBalance >= 0) "رصيد الديون لصالحك" else "الالتزامات أكبر",
                        color = Navy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("ملخص الديون", "نظرة سريعة على التزاماتك")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "مستحق لك",
                    value = amount(state.totalOwedToMe),
                    accent = Color(0xFF27866A),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "مستحق عليك",
                    value = amount(state.totalIowe),
                    accent = Color(0xFFC16B42),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("حركة هذا الشهر", "الدخل والمصروفات المسجلة")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "إجمالي الدخل",
                    value = amount(state.incomeThisMonth),
                    accent = Color(0xFF27866A),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "إجمالي المصروفات",
                    value = amount(state.expensesThisMonth),
                    accent = Color(0xFFB94E55),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("الوصول السريع", "اختر القسم الذي تريد إدارته")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton("الديون", "إدارة الديون", Destinations.Debts, Modifier.weight(1f), onNavigate)
                ActionButton("المصروفات", "تسجيل ومراجعة", Destinations.Expenses, Modifier.weight(1f), onNavigate)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton("الدخل", "الرواتب والإيرادات", Destinations.Salary, Modifier.weight(1f), onNavigate)
                ActionButton("الإعدادات", "العملات والتطبيق", Destinations.Settings, Modifier.weight(1f), onNavigate)
            }
        }

        Text(
            "تأكد من تسجيل جميع العمليات لتكون مؤشراتك المالية دقيقة.",
            color = Color(0xFF778198),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color(0xFF778198), fontSize = 11.sp)
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        backgroundColor = Color.White,
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    title,
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }
            Text(
                value,
                color = Navy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActionButton(
    title: String,
    subtitle: String,
    route: String,
    modifier: Modifier,
    onNavigate: (String) -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        backgroundColor = Color.White,
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = Navy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color(0xFF778198), fontSize = 10.sp)
            Button(
                onClick = { onNavigate(route) },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = NavyLight,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.elevation(defaultElevation = 0.dp)
            ) {
                Text("فتح القسم", fontSize = 11.sp)
            }
        }
    }
}

private fun amount(value: Double): String =
    String.format(Locale.US, "%,.2f", value)
