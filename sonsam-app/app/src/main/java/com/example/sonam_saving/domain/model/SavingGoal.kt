package com.example.sonam_saving.domain.model

data class SavingGoal(
    val id: String,
    val title: String,
    val description: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val category: String
)
