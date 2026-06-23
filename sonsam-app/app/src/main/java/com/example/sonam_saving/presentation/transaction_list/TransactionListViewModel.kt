package com.example.sonam_saving.presentation.transaction_list

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.event.DataRefreshBus
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.domain.model.CategoryType
import kotlinx.coroutines.launch

class TransactionListViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<TransactionListState, TransactionListIntent, Nothing>(TransactionListState()) {

    private var lastVersion = DataRefreshBus.version.value

    init {
        loadCategories()
        load()
        viewModelScope.launch {
            DataRefreshBus.version.collect { v ->
                if (v != lastVersion) {
                    lastVersion = v
                    load(silent = true)
                }
            }
        }
    }

    fun refreshIfStale() {
        val current = DataRefreshBus.version.value
        if (current != lastVersion) {
            lastVersion = current
            load(silent = true)
        }
    }

    override fun handleIntent(intent: TransactionListIntent) {
        when (intent) {
            TransactionListIntent.Load -> load()
            is TransactionListIntent.FilterByType -> {
                setState { copy(filterType = intent.type) }
                load()
            }
            is TransactionListIntent.FilterBySource -> {
                setState { copy(filterSource = intent.source) }
                load()
            }
            is TransactionListIntent.FilterByCategory -> {
                setState { copy(filterCategoryId = intent.categoryId) }
                load()
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val income = repository.getCategories(CategoryType.INCOME)
            val expense = repository.getCategories(CategoryType.EXPENSE)
            val all = buildList {
                if (income is Result.Success) addAll(income.data)
                if (expense is Result.Success) addAll(expense.data)
            }
            setState { copy(categories = all) }
        }
    }

    private fun load(silent: Boolean = false) {
        viewModelScope.launch {
            setState { copy(isLoading = if (silent) isLoading else true, error = null) }
            val s = state.value
            val result = repository.getTransactions(
                type = s.filterType,
                source = s.filterSource,
                categoryId = s.filterCategoryId
            )
            when (result) {
                is Result.Success -> setState { copy(isLoading = false, items = result.data.items) }
                is Result.Error -> setState { copy(isLoading = false, error = result.message) }
                else -> setState { copy(isLoading = false) }
            }
        }
    }
}
