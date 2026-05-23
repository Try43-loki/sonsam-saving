package com.example.sonam_saving.data.repository

import com.example.sonam_saving.domain.model.SavingGoal
import com.example.sonam_saving.domain.repository.SavingRepository

class SavingRepositoryImpl : SavingRepository {
    
    override suspend fun getSavingGoals(): Result<List<SavingGoal>> {
        return try {
            val mockGoals = listOf(
                SavingGoal(
                    id = "1",
                    title = "Emergency Fund",
                    description = "Build emergency fund for 6 months",
                    targetAmount = 10000.0,
                    currentAmount = 5000.0,
                    category = "Emergency"
                ),
                SavingGoal(
                    id = "2",
                    title = "Vacation",
                    description = "Save for summer vacation",
                    targetAmount = 3000.0,
                    currentAmount = 1500.0,
                    category = "Travel"
                ),
                SavingGoal(
                    id = "3",
                    title = "New Laptop",
                    description = "Purchase a new laptop",
                    targetAmount = 1500.0,
                    currentAmount = 1000.0,
                    category = "Technology"
                )
            )
            Result.success(mockGoals)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSavingGoalById(id: String): Result<SavingGoal> {
        return try {
            val goal = SavingGoal(
                id = id,
                title = "Sample Goal",
                description = "This is a sample goal",
                targetAmount = 5000.0,
                currentAmount = 2500.0,
                category = "General"
            )
            Result.success(goal)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
