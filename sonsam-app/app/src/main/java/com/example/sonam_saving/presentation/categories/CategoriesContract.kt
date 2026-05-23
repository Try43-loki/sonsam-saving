package com.example.sonam_saving.presentation.categories

// STATE
data class CategoriesState(
    val isLoading: Boolean = false,
    val error: String? = null
)

// INTENT
sealed class CategoriesIntent {
    object LoadCategories : CategoriesIntent()
}

// EFFECT
sealed class CategoriesEffect {
    data class NavigateTo(val destination: String) : CategoriesEffect()
    data class ShowError(val message: String) : CategoriesEffect()
}
