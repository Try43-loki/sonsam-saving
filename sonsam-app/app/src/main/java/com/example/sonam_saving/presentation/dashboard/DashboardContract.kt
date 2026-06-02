package com.example.sonam_saving.presentation.dashboard

import com.example.sonam_saving.domain.model.DashboardSummary
import com.example.sonam_saving.domain.model.RecentTransaction
import java.math.BigDecimal

/** Everything the dashboard screen needs to draw. */
data class DashboardState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val todayLabel: String = "",
    val balance: BigDecimal = BigDecimal.ZERO,
    val summary: DashboardSummary? = null,
    val recent: List<RecentTransaction> = emptyList(),
    val savingsRateText: String? = null,
    val error: String? = null
)

sealed interface DashboardIntent {
    /** Pull fresh mock (later: API) data when screen opens or user pulls to refresh. */
    data object Load : DashboardIntent
    data object Refresh : DashboardIntent
}

sealed interface DashboardEffect {
    /** User tapped Add Income — open add-transaction with type=income. */
    data object OpenAddIncome : DashboardEffect
    /** User tapped Add Expense — open add-transaction with type=expense. */
    data object OpenAddExpense : DashboardEffect
    /** User tapped a recent transaction row. */
    data class OpenTransactionDetail(val transactionId: String) : DashboardEffect
}
