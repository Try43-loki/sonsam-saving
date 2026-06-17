package com.example.sonam_saving.presentation.transaction_add

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.domain.model.Category
import com.example.sonam_saving.domain.model.CategoryType
import com.example.sonam_saving.domain.model.TransactionSource
import com.example.sonam_saving.domain.model.TransactionType
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate

data class TransactionAddState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isTransferLocked: Boolean = false,
    val amountText: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val error: String? = null
)

sealed interface TransactionAddIntent {
    data class AmountChanged(val value: String) : TransactionAddIntent
    data class TypeChanged(val type: TransactionType) : TransactionAddIntent
    data class CategorySelected(val id: String) : TransactionAddIntent
    data class DateChanged(val date: LocalDate) : TransactionAddIntent
    data class NoteChanged(val value: String) : TransactionAddIntent
    data object Save : TransactionAddIntent
}

sealed interface TransactionAddEffect {
    data object Saved : TransactionAddEffect
}

class TransactionAddViewModel(
    prefilledType: String?,
    private val transactionId: String?,
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<TransactionAddState, TransactionAddIntent, TransactionAddEffect>(
    TransactionAddState(
        type = when (prefilledType) {
            "income" -> TransactionType.INCOME
            else -> TransactionType.EXPENSE
        },
        isEditMode = transactionId != null
    )
) {

    init {
        viewModelScope.launch {
            if (transactionId != null) {
                loadForEdit(transactionId)
            } else {
                loadCategories(state.value.type)
            }
        }
    }

    override fun handleIntent(intent: TransactionAddIntent) {
        when (intent) {
            is TransactionAddIntent.AmountChanged -> setState { copy(amountText = intent.value, error = null) }
            is TransactionAddIntent.TypeChanged -> {
                if (state.value.isTransferLocked) return
                setState { copy(type = intent.type, selectedCategoryId = null) }
                viewModelScope.launch { loadCategories(intent.type) }
            }
            is TransactionAddIntent.CategorySelected -> setState { copy(selectedCategoryId = intent.id) }
            is TransactionAddIntent.DateChanged -> setState { copy(date = intent.date) }
            is TransactionAddIntent.NoteChanged -> setState { copy(note = intent.value.take(500)) }
            TransactionAddIntent.Save -> save()
        }
    }

    private suspend fun loadForEdit(id: String) {
        setState { copy(isLoading = true) }
        when (val result = repository.getTransactionById(id)) {
            is Result.Success -> {
                val tx = result.data
                setState {
                    copy(
                        isLoading = false,
                        isTransferLocked = tx.source == TransactionSource.TRANSFER,
                        amountText = tx.amount.toPlainString(),
                        type = tx.type,
                        selectedCategoryId = tx.categoryId,
                        date = tx.date,
                        note = tx.note.orEmpty()
                    )
                }
                loadCategories(tx.type)
            }
            is Result.Error -> setState { copy(isLoading = false, error = result.message) }
            else -> setState { copy(isLoading = false) }
        }
    }

    private suspend fun loadCategories(type: TransactionType) {
        val catType = if (type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        when (val result = repository.getCategories(catType)) {
            is Result.Success -> setState { copy(categories = result.data) }
            else -> Unit
        }
    }

    private fun save() {
        val current = state.value
        if (current.isTransferLocked) {
            setState { copy(error = "Transfer transactions cannot be edited.") }
            return
        }
        val amount = current.amountText.toBigDecimalOrNull()
        if (amount == null || amount <= BigDecimal.ZERO) {
            setState { copy(error = "Enter a valid amount") }
            return
        }
        val categoryId = current.selectedCategoryId
        if (categoryId == null) {
            setState { copy(error = "Pick a category") }
            return
        }
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val result = if (current.isEditMode && transactionId != null) {
                repository.updateTransaction(
                    id = transactionId,
                    amount = amount,
                    categoryId = categoryId,
                    date = current.date,
                    note = current.note.ifBlank { null }
                )
            } else {
                repository.createTransaction(
                    amount = amount,
                    type = current.type,
                    categoryId = categoryId,
                    date = current.date,
                    note = current.note.ifBlank { null }
                )
            }
            when (result) {
                is Result.Success -> {
                    setState { copy(isLoading = false) }
                    sendEffect(TransactionAddEffect.Saved)
                }
                is Result.Error -> setState { copy(isLoading = false, error = result.message) }
                is Result.Unauthorized -> setState { copy(isLoading = false, error = "Session expired") }
                else -> setState { copy(isLoading = false) }
            }
        }
    }
}
