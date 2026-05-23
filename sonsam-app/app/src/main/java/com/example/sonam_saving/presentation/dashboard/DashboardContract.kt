package com.example.sonam_saving.presentation.dashboard

// STATE
data class DashboardState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class DashboardIntent {
    object LoadDashboard : DashboardIntent()
}

// EFFECT
sealed class DashboardEffect {
    data class NavigateTo(val destination: String) : DashboardEffect()
    data class ShowError(val message: String) : DashboardEffect()
}
