package com.example.sonam_saving.presentation.categories

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.domain.model.Category
import kotlinx.coroutines.launch

data class CategoriesState(
    val isLoading: Boolean = true,
    val items: List<Category> = emptyList()
)

sealed interface CategoriesIntent {
    data object Load : CategoriesIntent
}

class CategoriesViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<CategoriesState, CategoriesIntent, Nothing>(CategoriesState()) {

    init {
        handleIntent(CategoriesIntent.Load)
    }

    override fun handleIntent(intent: CategoriesIntent) {
        if (intent !is CategoriesIntent.Load) return
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            // Load both types for management screen preview
            val income = repository.getCategories(com.example.sonam_saving.domain.model.CategoryType.INCOME)
            val expense = repository.getCategories(com.example.sonam_saving.domain.model.CategoryType.EXPENSE)
            val all = mutableListOf<Category>()
            if (income is Result.Success) all.addAll(income.data)
            if (expense is Result.Success) all.addAll(expense.data)
            setState { copy(isLoading = false, items = all) }
        }
    }
}
