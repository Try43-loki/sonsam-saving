package com.example.sonam_saving.presentation.dashboard

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockFinanceRepository
import com.example.sonam_saving.ui.util.MoneyFormatter
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Loads dashboard data from [MockFinanceRepository].
 * When you connect the API, inject real repositories here — the screen code stays the same.
 */
class DashboardViewModel(
    private val repository: MockFinanceRepository = MockFinanceRepository()
) : BaseViewModel<DashboardState, DashboardIntent, DashboardEffect>(DashboardState()) {

    init {
        handleIntent(DashboardIntent.Load)
    }

    override fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.Load, DashboardIntent.Refresh -> loadDashboard()
        }
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            val userResult = repository.getUserProfile()
            val accountResult = repository.getAccount()
            val summaryResult = repository.getDashboardSummary()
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
