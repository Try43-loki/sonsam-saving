package com.example.sonam_saving.presentation.transaction_detail

import com.example.sonam_saving.domain.model.Transaction

data class TransactionDetailState(
    val isLoading: Boolean = true,
    val transaction: Transaction? = null,
    val canEdit: Boolean = false,
    val error: String? = null
)

sealed interface TransactionDetailIntent {
    data object Load : TransactionDetailIntent
    data object Delete : TransactionDetailIntent
}

sealed interface TransactionDetailEffect {
    data object Deleted : TransactionDetailEffect
    data class OpenEdit(val id: String) : TransactionDetailEffect
}
