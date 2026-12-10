package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizan.app.di.AppModule
import com.mizan.app.navigation.Destinations
import com.mizan.app.viewmodel.DashboardViewModel
import com.mizan.app.viewmodel.ViewModelFactory

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val repo = AppModule.provideRepository(context)
    val factory = ViewModelFactory(repo)
    val vm: DashboardViewModel = viewModel(factory = factory)
    
    val state by vm.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // العنوان
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("ميزان", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onNavigate("about") }) { Text("حول التطبيق") }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // بطاقة الرصيد
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("الرصيد الحالي: ${String.format("%.2f", state.netBalance)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("الديون المستحقة لي: ${String.format("%.2f", state.totalOwedToMe)}")
                Text("الديون المستحقة علي: ${String.format("%.2f", state.totalIowe)}")
                Text("مصروفات هذا الشهر: ${String.format("%.2f", state.expensesThisMonth)}")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // أزرار التنقل السريع
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = { onNavigate(Destinations.EXPENSES) }) { Text("المصروفات") }
            Button(onClick = { onNavigate(Destinations.DEBTS) }) { Text("الديون") }
            Button(onClick = { onNavigate(Destinations.SALARY) }) { Text("الراتب") }
        }
    }
}
