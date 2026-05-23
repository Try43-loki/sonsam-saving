package com.example.sonam_saving.presentation.settings

// STATE
data class SettingsState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class SettingsIntent {
    object LoadSettings : SettingsIntent()
}

// EFFECT
sealed class SettingsEffect {
    data class NavigateTo(val destination: String) : SettingsEffect()
    data class ShowError(val message: String) : SettingsEffect()
}
