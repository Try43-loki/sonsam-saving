package com.example.sonam_saving.presentation.transaction_detail

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.domain.model.TransactionSource
import kotlinx.coroutines.launch

/**
 * Shows one transaction. Edit/Delete hidden when source is transfer (API returns 403).
 */
class TransactionDetailViewModel(
    private val transactionId: String,
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<TransactionDetailState, TransactionDetailIntent, TransactionDetailEffect>(TransactionDetailState()) {

    init {
        handleIntent(TransactionDetailIntent.Load)
    }

    override fun handleIntent(intent: TransactionDetailIntent) {
        when (intent) {
            TransactionDetailIntent.Load -> load()
            TransactionDetailIntent.Delete -> delete()
        }
    }

    private fun delete() {
        viewModelScope.launch {
            when (val r = repository.deleteTransaction(transactionId)) {
                is Result.Success -> sendEffect(TransactionDetailEffect.Deleted)
                is Result.Error -> setState { copy(error = r.message) }
                else -> Unit
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            when (val result = repository.getTransactionById(transactionId)) {
                is Result.Success -> {
                    val tx = result.data
                    setState {
                        copy(
                            isLoading = false,
                            transaction = tx,
                            canEdit = tx.source != TransactionSource.TRANSFER
                        )
                    }
                }
                is Result.Error -> setState { copy(isLoading = false, error = result.message) }
                else -> setState { copy(isLoading = false) }
            }
        }
    }
}
