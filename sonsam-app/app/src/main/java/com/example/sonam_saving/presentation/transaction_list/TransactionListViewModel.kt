package com.example.sonam_saving.presentation.transaction_list

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class TransactionListViewModel : BaseViewModel<TransactionListState, TransactionListIntent, TransactionListEffect>(TransactionListState()) {

    init {
        handleIntent(TransactionListIntent.LoadTransactions)
    }

    override fun handleIntent(intent: TransactionListIntent) {
        when (intent) {
            is TransactionListIntent.LoadTransactions -> loadTransactions()
        }
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load transactions
            setState { copy(isLoading = false) }
        }
    }
}
