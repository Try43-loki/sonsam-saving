package com.example.sonam_saving.data.repository

import com.example.sonam_saving.data.remote.EmployeeApiService
import com.example.sonam_saving.domain.model.Employee
import com.example.sonam_saving.domain.repository.EmployeeRepository

class EmployeeRepositoryImpl(
    private val apiService: EmployeeApiService
) : EmployeeRepository {

    override suspend fun getEmployees(): Result<List<Employee>> {
        return try {
            val employees = apiService.getEmployees()
            Result.success(employees)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getEmployeeById(id: String): Result<Employee> {
        return try {
            val employees = apiService.getEmployees()
            val employee = employees.find { it.id == id }
                ?: throw Exception("Employee not found")
            Result.success(employee)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
