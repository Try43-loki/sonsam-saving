package com.example.sonam_saving.presentation.profile

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.launch

data class EditProfileState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val error: String? = null
)

sealed interface EditProfileIntent {
    data class FullNameChanged(val value: String) : EditProfileIntent
    data class PhoneChanged(val value: String) : EditProfileIntent
    data object Save : EditProfileIntent
}

sealed interface EditProfileEffect {
    data object Saved : EditProfileEffect
}

/** Backs the Edit Profile screen — maps to GET /users/me (prefill) and PUT /users/me (save). */
class EditProfileViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<EditProfileState, EditProfileIntent, EditProfileEffect>(EditProfileState()) {

    init {
        viewModelScope.launch {
            when (val r = repository.getUserProfile()) {
                is Result.Success -> setState {
                    copy(
                        isLoading = false,
                        fullName = r.data.fullName,
                        phone = r.data.phone.orEmpty(),
                        email = r.data.email
                    )
                }
                is Result.Error -> setState { copy(isLoading = false, error = r.message) }
                else -> setState { copy(isLoading = false) }
            }
        }
    }

    override fun handleIntent(intent: EditProfileIntent) {
        when (intent) {
            is EditProfileIntent.FullNameChanged -> setState { copy(fullName = intent.value, error = null) }
            is EditProfileIntent.PhoneChanged -> setState { copy(phone = intent.value.filter { it.isDigit() }, error = null) }
            EditProfileIntent.Save -> save()
        }
    }

    private fun save() {
        val name = state.value.fullName.trim()
        if (name.isEmpty()) {
            setState { copy(error = "Name cannot be empty") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSaving = true, error = null) }
            when (val r = repository.updateUserProfile(name, state.value.phone)) {
                is Result.Success -> {
                    setState { copy(isSaving = false) }
                    sendEffect(EditProfileEffect.Saved)
                }
                is Result.Error -> setState { copy(isSaving = false, error = r.message) }
                else -> setState { copy(isSaving = false) }
            }
        }
    }
}
