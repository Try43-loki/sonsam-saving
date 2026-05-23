package com.example.sonam_saving.domain.model

import com.google.gson.annotations.SerializedName

data class Employee(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("emp_name")
    val name: String,
    
    @SerializedName("emp_age")
    val age: Int,
    
    @SerializedName("emp_phone")
    val phone: String
)
