package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.local.entities.Salary
import com.mizan.app.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SalaryViewModel(private val repo: AppRepository) : ViewModel() {
    val salaries: StateFlow<List<Salary>> =
        repo.getAllSalaries().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addSalary(salary: Salary) = viewModelScope.launch {
        if (salary.amount > 0.0 && salary.month in 1..12 && salary.year > 0) repo.addSalary(salary)
    }
    fun updateSalary(salary: Salary) = viewModelScope.launch {
        if (salary.amount > 0.0 && salary.month in 1..12 && salary.year > 0) repo.updateSalary(salary)
    }
    fun deleteSalary(salary: Salary) = viewModelScope.launch { repo.deleteSalary(salary) }
}
