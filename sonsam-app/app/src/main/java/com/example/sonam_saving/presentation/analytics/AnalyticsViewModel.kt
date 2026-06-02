package com.example.sonam_saving.presentation.analytics

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockFinanceRepository
import com.example.sonam_saving.domain.model.CategoryReport
import com.example.sonam_saving.domain.model.MonthlyReport
import com.example.sonam_saving.domain.model.TrendPoint
import com.example.sonam_saving.domain.model.TransactionType
import kotlinx.coroutines.launch

data class AnalyticsState(
    val isLoading: Boolean = true,
    val reportType: TransactionType = TransactionType.EXPENSE,
    val monthly: MonthlyReport? = null,
    val categoryReport: CategoryReport? = null,
    val trends: List<TrendPoint> = emptyList(),
    val error: String? = null
)

sealed interface AnalyticsIntent {
    data object Load : AnalyticsIntent
    data class ToggleReportType(val type: TransactionType) : AnalyticsIntent
}

class AnalyticsViewModel(
    private val repository: MockFinanceRepository = MockFinanceRepository()
) : BaseViewModel<AnalyticsState, AnalyticsIntent, Nothing>(AnalyticsState()) {

    init {
        handleIntent(AnalyticsIntent.Load)
    }

    override fun handleIntent(intent: AnalyticsIntent) {
        when (intent) {
            AnalyticsIntent.Load -> load()
            is AnalyticsIntent.ToggleReportType -> {
                setState { copy(reportType = intent.type) }
                loadCategoryReport(intent.type)
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val monthly = repository.getMonthlyReport()
            val trends = repository.getTrends(6)
            loadCategoryReport(state.value.reportType)
            if (monthly is Result.Success && trends is Result.Success) {
                setState { copy(isLoading = false, monthly = monthly.data, trends = trends.data) }
            } else {
                setState { copy(isLoading = false, error = "Could not load reports") }
            }
        }
    }

    private fun loadCategoryReport(type: TransactionType) {
        viewModelScope.launch {
            when (val r = repository.getCategoryReport(type)) {
                is Result.Success -> setState { copy(categoryReport = r.data) }
                else -> Unit
            }
        }
    }
}
