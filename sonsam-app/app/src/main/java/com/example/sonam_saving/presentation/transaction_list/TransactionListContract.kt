package com.example.sonam_saving.presentation.transaction_list

import com.example.sonam_saving.domain.model.Category
import com.example.sonam_saving.domain.model.Transaction
import com.example.sonam_saving.domain.model.TransactionSource
import com.example.sonam_saving.domain.model.TransactionType

data class TransactionListState(
    val isLoading: Boolean = true,
    val items: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val filterType: TransactionType? = null,
    val filterSource: TransactionSource? = null,
    val filterCategoryId: String? = null,
    val error: String? = null
) {
    val selectedCategoryName: String?
        get() = categories.firstOrNull { it.id == filterCategoryId }?.name
}

sealed interface TransactionListIntent {
    data object Load : TransactionListIntent
    data class FilterByType(val type: TransactionType?) : TransactionListIntent
    data class FilterBySource(val source: TransactionSource?) : TransactionListIntent
    data class FilterByCategory(val categoryId: String?) : TransactionListIntent
}
