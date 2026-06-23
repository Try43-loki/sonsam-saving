package com.example.sonam_saving.presentation.analytics

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.event.DataRefreshBus
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.domain.model.CategoryReport
import com.example.sonam_saving.domain.model.MonthlyReport
import com.example.sonam_saving.domain.model.TrendPoint
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.domain.model.WeeklyReport
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class AnalyticsState(
    val isLoading: Boolean = true,
    val reportType: TransactionType = TransactionType.EXPENSE,
    val period: YearMonth = YearMonth.now(),
    val monthly: MonthlyReport? = null,
    val categoryReport: CategoryReport? = null,
    val trends: List<TrendPoint> = emptyList(),
    val weekly: List<WeeklyReport> = emptyList(),
    val error: String? = null
) {
    val periodLabel: String
        get() = "${period.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${period.year}"

    val canGoNext: Boolean get() = period < YearMonth.now()
}

sealed interface AnalyticsIntent {
    data object Load : AnalyticsIntent
    data class ToggleReportType(val type: TransactionType) : AnalyticsIntent
    data object PrevPeriod : AnalyticsIntent
    data object NextPeriod : AnalyticsIntent
}

class AnalyticsViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<AnalyticsState, AnalyticsIntent, Nothing>(AnalyticsState()) {

    private var lastVersion = DataRefreshBus.version.value

    init {
        load()
        viewModelScope.launch {
            DataRefreshBus.version.collect { v ->
                if (v != lastVersion) {
                    lastVersion = v
                    load(silent = true)
                }
            }
        }
    }

    fun refreshIfStale() {
        val current = DataRefreshBus.version.value
        if (current != lastVersion) {
            lastVersion = current
            load(silent = true)
        }
    }

    override fun handleIntent(intent: AnalyticsIntent) {
        when (intent) {
            AnalyticsIntent.Load -> load()
            is AnalyticsIntent.ToggleReportType -> {
                setState { copy(reportType = intent.type) }
                loadCategoryReport(intent.type)
            }
            AnalyticsIntent.PrevPeriod -> {
                setState { copy(period = period.minusMonths(1)) }
                load()
            }
            AnalyticsIntent.NextPeriod -> {
                if (!state.value.canGoNext) return
                setState { copy(period = period.plusMonths(1)) }
                load()
            }
        }
    }

    private fun load(silent: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = if (silent) isLoading else true) }
            val period = state.value.period
            val month = period.monthValue
            val year = period.year
            val monthly = repository.getMonthlyReport(month, year)
            val trends = repository.getTrends(6)
            val weekly = repository.getWeeklyReport(month, year)
            loadCategoryReport(state.value.reportType)
            if (monthly is Result.Success && trends is Result.Success && weekly is Result.Success) {
                setState {
                    copy(
                        isLoading = false,
                        monthly = monthly.data,
                        trends = trends.data,
                        weekly = weekly.data
                    )
                }
            } else {
                setState { copy(isLoading = false, error = "Could not load reports") }
            }
        }
    }

    private fun loadCategoryReport(type: TransactionType) {
        viewModelScope.launch {
            val period = state.value.period
            when (val r = repository.getCategoryReport(type, period.monthValue, period.year)) {
                is Result.Success -> setState { copy(categoryReport = r.data) }
                else -> Unit
            }
        }
    }
}
