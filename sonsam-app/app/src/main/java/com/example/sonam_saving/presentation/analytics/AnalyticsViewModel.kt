package com.example.sonam_saving.presentation.analytics

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class AnalyticsViewModel : BaseViewModel<AnalyticsState, AnalyticsIntent, AnalyticsEffect>(AnalyticsState()) {

    init {
        handleIntent(AnalyticsIntent.LoadAnalytics)
    }

    override fun handleIntent(intent: AnalyticsIntent) {
        when (intent) {
            is AnalyticsIntent.LoadAnalytics -> loadAnalytics()
        }
    }

    private fun loadAnalytics() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load analytics data
            setState { copy(isLoading = false) }
        }
    }
}
