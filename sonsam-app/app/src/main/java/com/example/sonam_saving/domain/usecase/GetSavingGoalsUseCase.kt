package com.example.sonam_saving.domain.usecase

import com.example.sonam_saving.domain.model.SavingGoal
import com.example.sonam_saving.domain.repository.SavingRepository

class GetSavingGoalsUseCase(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(): Result<List<SavingGoal>> {
        return repository.getSavingGoals()
    }
}
