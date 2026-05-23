package com.example.sonam_saving.presentation.analytics

// STATE
data class AnalyticsState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class AnalyticsIntent {
    object LoadAnalytics : AnalyticsIntent()
}

// EFFECT
sealed class AnalyticsEffect {
    data class NavigateTo(val destination: String) : AnalyticsEffect()
    data class ShowError(val message: String) : AnalyticsEffect()
}
