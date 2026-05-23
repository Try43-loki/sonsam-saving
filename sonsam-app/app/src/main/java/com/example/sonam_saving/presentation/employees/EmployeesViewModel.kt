package com.example.sonam_saving.presentation.employees

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.domain.usecase.GetEmployeesUseCase
import kotlinx.coroutines.launch

class EmployeesViewModel(
    private val getEmployeesUseCase: GetEmployeesUseCase
) : BaseViewModel<EmployeesState, EmployeesIntent, EmployeesEffect>(EmployeesState()) {

    init {
        handleIntent(EmployeesIntent.LoadEmployees)
    }

    override fun handleIntent(intent: EmployeesIntent) {
        when (intent) {
            is EmployeesIntent.LoadEmployees -> loadEmployees()
            is EmployeesIntent.RefreshEmployees -> loadEmployees(refresh = true)
            is EmployeesIntent.EmployeeClicked -> navigateToDetail(intent.employeeId)
        }
    }

    private fun loadEmployees(refresh: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            getEmployeesUseCase()
                .onSuccess { employees ->
                    setState {
                        copy(
                            isLoading = false,
                            employees = employees
                        )
                    }
                }
                .onFailure { e ->
                    setState {
                        copy(
                            isLoading = false,
                            error = e.message ?: "Unknown error occurred"
                        )
                    }
                    sendEffect(EmployeesEffect.ShowError(e.message ?: "Unknown error occurred"))
                }
        }
    }

    private fun navigateToDetail(employeeId: String) {
        sendEffect(EmployeesEffect.NavigateToDetail(employeeId))
    }
}
