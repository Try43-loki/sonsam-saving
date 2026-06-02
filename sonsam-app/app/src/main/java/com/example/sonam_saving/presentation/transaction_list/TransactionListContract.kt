package com.example.sonam_saving.presentation.transaction_list

import com.example.sonam_saving.domain.model.Transaction
import com.example.sonam_saving.domain.model.TransactionType

data class TransactionListState(
    val isLoading: Boolean = true,
    val items: List<Transaction> = emptyList(),
    val filterType: TransactionType? = null,
    val error: String? = null
)

sealed interface TransactionListIntent {
    data object Load : TransactionListIntent
    /** Switch between All / Income / Expense filter chips. */
    data class FilterByType(val type: TransactionType?) : TransactionListIntent
}

sealed interface TransactionListEffect {
    data class OpenDetail(val id: String) : TransactionListEffect
}
