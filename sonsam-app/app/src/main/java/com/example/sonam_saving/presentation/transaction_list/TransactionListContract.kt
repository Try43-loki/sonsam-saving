package com.example.sonam_saving.presentation.transaction_list

// STATE
data class TransactionListState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class TransactionListIntent {
    object LoadTransactions : TransactionListIntent()
}

// EFFECT
sealed class TransactionListEffect {
    data class NavigateTo(val destination: String) : TransactionListEffect()
    data class ShowError(val message: String) : TransactionListEffect()
}
