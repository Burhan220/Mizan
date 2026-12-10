package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizan.app.di.AppModule
import com.mizan.app.viewmodel.ExpenseViewModel
import com.mizan.app.viewmodel.ViewModelFactory

@Composable
fun ExpensesScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val repo = AppModule.provideRepository(context)
    val factory = ViewModelFactory(repo)
    val vm: ExpenseViewModel = viewModel(factory = factory)

    // 🔥 الحل الأول: إضافة initial = emptyList()
    val expenses by vm.expenses.collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // 🔥 الحل الثاني: استبدال h5 بـ titleLarge
        Text("المصروفات", style = MaterialTheme.typography.titleLarge) 
        Spacer(modifier = Modifier.height(10.dp))
        
        LazyColumn {
            items(expenses) { expense ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(text = expense.description, style = MaterialTheme.typography.bodyLarge) 
                        Text(text = expense.amount.toString())
                    }
                }
            }
        }
    }
}
