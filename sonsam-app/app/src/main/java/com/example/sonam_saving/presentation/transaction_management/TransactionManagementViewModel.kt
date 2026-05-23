package com.example.sonam_saving.presentation.transaction_management

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class TransactionManagementViewModel : BaseViewModel<TransactionManagementState, TransactionManagementIntent, TransactionManagementEffect>(TransactionManagementState()) {

    init {
        handleIntent(TransactionManagementIntent.LoadData)
    }

    override fun handleIntent(intent: TransactionManagementIntent) {
        when (intent) {
            is TransactionManagementIntent.LoadData -> loadData()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load transaction management data
            setState { copy(isLoading = false) }
        }
    }
}
