package com.example.sonam_saving.data.remote

import com.example.sonam_saving.domain.model.Employee
import retrofit2.http.GET

interface EmployeeApiService {
    @GET("api/v1/employee")
    suspend fun getEmployees(): List<Employee>
}
