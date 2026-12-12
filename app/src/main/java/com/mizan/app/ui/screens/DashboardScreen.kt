package com.mizan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizan.app.di.AppModule
import com.mizan.app.navigation.Destinations
import com.mizan.app.ui.theme.*
import com.mizan.app.viewmodel.DashboardViewModel
import com.mizan.app.viewmodel.ViewModelFactory

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val repo = AppModule.provideRepository(context)
    val factory = ViewModelFactory(repo)
    val vm: DashboardViewModel = viewModel(factory = factory)
    
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp)
    ) {
        // الترحيب والتاريخ
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("أهلاً بك 👋", fontSize = 16.sp, color = TextGray)
                Text("ميزانك المالي", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            IconButton(onClick = { onNavigate("about") }) {
                Icon(Icons.Default.Person, contentDescription = "حول", tint = PrimaryBlue)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // بطاقة الرصيد الرئيسية (بتدرج لوني احترافي)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(GradientStart, GradientEnd)
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text("الرصيد الإجمالي", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = String.format("%.2f YER", state.netBalance),
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // بطاقات الدخل والمصروفات
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "المستحق لي",
                amount = state.totalOwedToMe,
                icon = Icons.Default.ArrowDownward,
                color = IncomeGreen
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "المستحق علي",
                amount = state.totalIowe,
                icon = Icons.Default.ArrowUpward,
                color = ExpenseRed
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // أزرار الإجراءات السريعة
        Text("إجراءات سريعة", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ActionButton(title = "المصروفات", icon = Icons.Default.ShoppingCart, onClick = { onNavigate(Destinations.EXPENSES) })
            ActionButton(title = "الديون", icon = Icons.Default.People, onClick = { onNavigate(Destinations.DEBTS) })
            ActionButton(title = "الراتب", icon = Icons.Default.Payments, onClick = { onNavigate(Destinations.SALARY) })
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, amount: Double, icon: ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontSize = 12.sp, color = TextGray)
            Text(String.format("%.2f", amount), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }
    }
}

@Composable
fun ActionButton(title: String, icon: ImageVector, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardWhite)
        ) {
            Icon(icon, contentDescription = title, tint = PrimaryBlue)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 12.sp, color = TextDark)
    }
}
