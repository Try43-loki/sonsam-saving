package com.example.sonam_saving.presentation.transaction_management

// STATE
data class TransactionManagementState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class TransactionManagementIntent {
    object LoadData : TransactionManagementIntent()
}

// EFFECT
sealed class TransactionManagementEffect {
    data class NavigateTo(val destination: String) : TransactionManagementEffect()
    data class ShowError(val message: String) : TransactionManagementEffect()
}
