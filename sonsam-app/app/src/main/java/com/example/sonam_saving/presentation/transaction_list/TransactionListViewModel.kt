package com.example.sonam_saving.presentation.transaction_list

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockFinanceRepository
import com.example.sonam_saving.domain.model.TransactionType
import kotlinx.coroutines.launch

/**
 * Loads paginated transactions from mock data.
 * Later: pass filters to GET /transactions?type&page&limit.
 */
class TransactionListViewModel(
    private val repository: MockFinanceRepository = MockFinanceRepository()
) : BaseViewModel<TransactionListState, TransactionListIntent, TransactionListEffect>(TransactionListState()) {

    init {
        handleIntent(TransactionListIntent.Load)
    }

    override fun handleIntent(intent: TransactionListIntent) {
        when (intent) {
            TransactionListIntent.Load -> load()
            is TransactionListIntent.FilterByType -> {
                setState { copy(filterType = intent.type) }
                load(intent.type)
            }
        }
    }

    private fun load(filterType: TransactionType? = state.value.filterType) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            val result = repository.getTransactions(type = filterType)
            when (result) {
                is Result.Success -> setState { copy(isLoading = false, items = result.data.items) }
                is Result.Error -> setState { copy(isLoading = false, error = result.message) }
                else -> setState { copy(isLoading = false) }
            }
        }
    }
}
