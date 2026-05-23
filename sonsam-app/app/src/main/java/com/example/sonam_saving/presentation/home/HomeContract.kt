package com.example.sonam_saving.presentation.home

import com.example.sonam_saving.domain.model.SavingGoal

// STATE
data class HomeState(
    val isLoading: Boolean = false,
    val savingGoals: List<SavingGoal> = emptyList(),
    val error: String? = null,
    val totalSaved: Double = 0.0,
    val totalTarget: Double = 0.0
)

// INTENT
sealed class HomeIntent {
    object LoadSavingGoals : HomeIntent()
    object RefreshGoals : HomeIntent()
    data class GoalClicked(val goalId: String) : HomeIntent()
    object AddGoalClicked : HomeIntent()
}

// EFFECT
sealed class HomeEffect {
    data class NavigateToDetail(val goalId: String) : HomeEffect()
    object NavigateToAddGoal : HomeEffect()
    data class ShowError(val message: String) : HomeEffect()
}
