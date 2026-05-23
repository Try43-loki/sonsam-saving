package com.example.sonam_saving.domain.repository

import com.example.sonam_saving.domain.model.SavingGoal

interface SavingRepository {
    suspend fun getSavingGoals(): Result<List<SavingGoal>>
    suspend fun getSavingGoalById(id: String): Result<SavingGoal>
}
