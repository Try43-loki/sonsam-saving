package com.example.sonam_saving.presentation.dashboard

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class DashboardViewModel : BaseViewModel<DashboardState, DashboardIntent, DashboardEffect>(DashboardState()) {

    init {
        handleIntent(DashboardIntent.LoadDashboard)
    }

    override fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.LoadDashboard -> loadDashboard()
        }
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load dashboard data
            setState { copy(isLoading = false) }
        }
    }
}
