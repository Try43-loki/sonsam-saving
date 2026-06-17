package com.example.sonam_saving.presentation.dashboard

import com.example.sonam_saving.domain.model.DashboardSummary
import com.example.sonam_saving.domain.model.RecentTransaction
import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class DashboardState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val todayLabel: String = "",
    val balance: BigDecimal = BigDecimal.ZERO,
    val period: YearMonth = YearMonth.now(),
    val summary: DashboardSummary? = null,
    val recent: List<RecentTransaction> = emptyList(),
    val savingsRateText: String? = null,
    val error: String? = null
) {
    val periodLabel: String
        get() = "${period.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${period.year}"

    val canGoNext: Boolean get() = period < YearMonth.now()
}

sealed interface DashboardIntent {
    data object Load : DashboardIntent
    data object Refresh : DashboardIntent
    data object PrevPeriod : DashboardIntent
    data object NextPeriod : DashboardIntent
}
