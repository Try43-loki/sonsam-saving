package com.example.sonam_saving.presentation.transaction_detail

// STATE
data class TransactionDetailState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class TransactionDetailIntent {
    data class LoadTransaction(val transactionId: String) : TransactionDetailIntent()
}

// EFFECT
sealed class TransactionDetailEffect {
    object NavigateBack : TransactionDetailEffect()
    data class ShowError(val message: String) : TransactionDetailEffect()
}
