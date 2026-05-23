package com.example.sonam_saving.domain.repository

import com.example.sonam_saving.domain.model.Employee

interface EmployeeRepository {
    suspend fun getEmployees(): Result<List<Employee>>
    suspend fun getEmployeeById(id: String): Result<Employee>
}
