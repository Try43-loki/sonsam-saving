package com.example.sonam_saving.presentation.home

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.domain.usecase.GetSavingGoalsUseCase
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getSavingGoalsUseCase: GetSavingGoalsUseCase
) : BaseViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    init {
        handleIntent(HomeIntent.LoadSavingGoals)
    }

    override fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadSavingGoals -> loadSavingGoals()
            is HomeIntent.RefreshGoals -> loadSavingGoals(refresh = true)
            is HomeIntent.GoalClicked -> navigateToDetail(intent.goalId)
            is HomeIntent.AddGoalClicked -> navigateToAddGoal()
        }
    }

    private fun loadSavingGoals(refresh: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            getSavingGoalsUseCase()
                .onSuccess { goals ->
                    val totalTarget = goals.sumOf { it.targetAmount }
                    val totalSaved = goals.sumOf { it.currentAmount }
                    setState {
                        copy(
                            isLoading = false,
                            savingGoals = goals,
                            totalTarget = totalTarget,
                            totalSaved = totalSaved
                        )
                    }
                }
                .onFailure { e ->
                    setState {
                        copy(
                            isLoading = false,
                            error = e.message ?: "Unknown error occurred"
                        )
                    }
                    sendEffect(HomeEffect.ShowError(e.message ?: "Unknown error occurred"))
                }
        }
    }

    private fun navigateToDetail(goalId: String) {
        sendEffect(HomeEffect.NavigateToDetail(goalId))
    }

    private fun navigateToAddGoal() {
        sendEffect(HomeEffect.NavigateToAddGoal)
    }
}
