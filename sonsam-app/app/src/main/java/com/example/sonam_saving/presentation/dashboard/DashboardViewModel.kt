package com.example.sonam_saving.presentation.dashboard

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.event.DataRefreshBus
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.ui.util.MoneyFormatter
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class DashboardViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<DashboardState, DashboardIntent, Nothing>(DashboardState()) {

    private var lastVersion = DataRefreshBus.version.value

    init {
        loadDashboard()
        viewModelScope.launch {
            DataRefreshBus.version.collect { v ->
                if (v != lastVersion) {
                    lastVersion = v
                    loadDashboard(silent = true)
                }
            }
        }
    }

    /** Called when the screen returns to the foreground; reloads only if data changed elsewhere. */
    fun refreshIfStale() {
        val current = DataRefreshBus.version.value
        if (current != lastVersion) {
            lastVersion = current
            loadDashboard(silent = true)
        }
    }

    override fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.Load, DashboardIntent.Refresh -> loadDashboard()
            DashboardIntent.PrevPeriod -> {
                setState { copy(period = period.minusMonths(1)) }
                loadDashboard()
            }
            DashboardIntent.NextPeriod -> {
                if (!state.value.canGoNext) return
                setState { copy(period = period.plusMonths(1)) }
                loadDashboard()
            }
        }
    }

    private fun loadDashboard(silent: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = if (silent) isLoading else true, error = null) }

            val period = state.value.period
            val userResult = repository.getUserProfile()
            val accountResult = repository.getAccount()
            val summaryResult = repository.getDashboardSummary(period.monthValue, period.year)
            val recentResult = repository.getRecentTransactions(limit = 5)

            if (userResult is Result.Success &&
                accountResult is Result.Success &&
                summaryResult is Result.Success &&
                recentResult is Result.Success
            ) {
                val summary = summaryResult.data
                val rate = MoneyFormatter.savingsRatePercent(summary.totalIncome, summary.totalExpense)
                val rateText = rate?.let { "Savings rate: $it% of income" }

                setState {
                    copy(
                        isLoading = false,
                        firstName = userResult.data.fullName.substringBefore(" "),
                        todayLabel = LocalDate.now().format(
                            DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
                        ),
                        balance = accountResult.data.balance,
                        summary = summary,
                        recent = recentResult.data,
                        savingsRateText = rateText
                    )
                }
            } else {
                val message = listOfNotNull(
                    (userResult as? Result.Error)?.message,
                    (accountResult as? Result.Error)?.message
                ).firstOrNull() ?: "Could not load dashboard"
                setState { copy(isLoading = false, error = message) }
            }
        }
    }
}
