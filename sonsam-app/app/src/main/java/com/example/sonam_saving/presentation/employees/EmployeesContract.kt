package com.example.sonam_saving.presentation.employees

import com.example.sonam_saving.domain.model.Employee

// STATE
data class EmployeesState(
    val isLoading: Boolean = false,
    val employees: List<Employee> = emptyList(),
    val error: String? = null
)

// INTENT
sealed class EmployeesIntent {
    object LoadEmployees : EmployeesIntent()
    object RefreshEmployees : EmployeesIntent()
    data class EmployeeClicked(val employeeId: String) : EmployeesIntent()
}

// EFFECT
sealed class EmployeesEffect {
    data class NavigateToDetail(val employeeId: String) : EmployeesEffect()
    data class ShowError(val message: String) : EmployeesEffect()
}
