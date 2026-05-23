package com.example.sonam_saving.domain.usecase

import com.example.sonam_saving.domain.model.Employee
import com.example.sonam_saving.domain.repository.EmployeeRepository

class GetEmployeesUseCase(
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(): Result<List<Employee>> {
        return repository.getEmployees()
    }
}
