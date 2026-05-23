package com.example.sonam_saving.presentation.categories

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class CategoriesViewModel : BaseViewModel<CategoriesState, CategoriesIntent, CategoriesEffect>(CategoriesState()) {

    init {
        handleIntent(CategoriesIntent.LoadCategories)
    }

    override fun handleIntent(intent: CategoriesIntent) {
        when (intent) {
            is CategoriesIntent.LoadCategories -> loadCategories()
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load categories
            setState { copy(isLoading = false) }
        }
    }
}
