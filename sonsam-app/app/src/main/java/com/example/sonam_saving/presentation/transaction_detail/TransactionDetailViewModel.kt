package com.example.sonam_saving.presentation.transaction_detail

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class TransactionDetailViewModel(
    private val transactionId: String
) : BaseViewModel<TransactionDetailState, TransactionDetailIntent, TransactionDetailEffect>(TransactionDetailState()) {

    init {
        handleIntent(TransactionDetailIntent.LoadTransaction(transactionId))
    }

    override fun handleIntent(intent: TransactionDetailIntent) {
        when (intent) {
            is TransactionDetailIntent.LoadTransaction -> loadTransaction(intent.transactionId)
        }
    }

    private fun loadTransaction(id: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load transaction details
            setState { copy(isLoading = false) }
        }
    }
}
