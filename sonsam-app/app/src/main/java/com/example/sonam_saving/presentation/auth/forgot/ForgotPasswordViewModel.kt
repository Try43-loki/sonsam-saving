package com.example.sonam_saving.presentation.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class ForgotPasswordState(
    val email: String = "",
    val step: Int = 1,
    val resetCode: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ForgotPasswordIntent {
    data class EmailChanged(val value: String) : ForgotPasswordIntent
    data object RequestReset : ForgotPasswordIntent
    data class CodeChanged(val value: String) : ForgotPasswordIntent
    data object SubmitCode : ForgotPasswordIntent
    data class PasswordChanged(val value: String) : ForgotPasswordIntent
    data class ConfirmPasswordChanged(val value: String) : ForgotPasswordIntent
    data object SubmitReset : ForgotPasswordIntent
    data object DismissError : ForgotPasswordIntent
    data object GoBack : ForgotPasswordIntent
}

sealed interface ForgotPasswordEffect {
    data object NavigateToLogin : ForgotPasswordEffect
}

class ForgotPasswordViewModel(private val authRepository: AuthRepository) : ViewModel(),
    com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost {
    private val _state = MutableStateFlow(ForgotPasswordState())
    override val state = _state.asStateFlow()
    
    private val _effect = Channel<ForgotPasswordEffect>()
    override val effect = _effect.receiveAsFlow()
    
    override fun onIntent(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.EmailChanged -> {
                _state.value = _state.value.copy(email = intent.value)
            }
            is ForgotPasswordIntent.CodeChanged -> {
                _state.value = _state.value.copy(resetCode = intent.value.take(6))
            }
            is ForgotPasswordIntent.PasswordChanged -> {
                _state.value = _state.value.copy(newPassword = intent.value)
            }
            is ForgotPasswordIntent.ConfirmPasswordChanged -> {
                _state.value = _state.value.copy(confirmPassword = intent.value)
            }
            is ForgotPasswordIntent.RequestReset -> requestReset()
            is ForgotPasswordIntent.SubmitCode -> submitCode()
            is ForgotPasswordIntent.SubmitReset -> submitReset()
            is ForgotPasswordIntent.DismissError -> {
                _state.value = _state.value.copy(errorMessage = null)
            }
            is ForgotPasswordIntent.GoBack -> {
                if (_state.value.step > 1) {
                    _state.value = _state.value.copy(step = _state.value.step - 1)
                }
            }
        }
    }
    
    private fun requestReset() {
        if (_state.value.email.isEmpty()) {
            _state.value = _state.value.copy(errorMessage = "Email is required")
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            val result = authRepository.forgotPassword(_state.value.email)
            
            when (result) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isLoading = false, step = 2)
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                }
                is Result.Unauthorized -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Session expired")
                }
                is Result.Loading -> {}
            }
        }
    }
    
    private fun submitCode() {
        if (_state.value.resetCode.length != 6) {
            _state.value = _state.value.copy(errorMessage = "Code must be 6 digits")
            return
        }
        _state.value = _state.value.copy(step = 3, errorMessage = null)
    }

    private fun submitReset() {
        if (_state.value.resetCode.length != 6) {
            _state.value = _state.value.copy(errorMessage = "Code must be 6 digits")
            return
        }
        if (_state.value.newPassword.length < 8) {
            _state.value = _state.value.copy(errorMessage = "Password must be at least 8 characters")
            return
        }
        if (_state.value.newPassword != _state.value.confirmPassword) {
            _state.value = _state.value.copy(errorMessage = "Passwords don't match")
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            val result = authRepository.resetPassword(
                _state.value.email,
                _state.value.resetCode,
                _state.value.newPassword
            )
            
            when (result) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.send(ForgotPasswordEffect.NavigateToLogin)
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                }
                is Result.Unauthorized -> {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Session expired")
                }
                is Result.Loading -> {}
            }
        }
    }
}
