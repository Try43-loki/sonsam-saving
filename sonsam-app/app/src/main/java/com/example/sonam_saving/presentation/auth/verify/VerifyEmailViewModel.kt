package com.example.sonam_saving.presentation.auth.verify

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class VerifyEmailState(
    val email: String = "",
    val code: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val codeError: String? = null,
    val resendCountdown: Int = 0,
    val canResend: Boolean = true
)

sealed interface VerifyEmailIntent {
    data class CodeChanged(val value: String) : VerifyEmailIntent
    data object Submit : VerifyEmailIntent
    data object Resend : VerifyEmailIntent
    data object DismissError : VerifyEmailIntent
}

sealed interface VerifyEmailEffect {
    data object NavigateToHome : VerifyEmailEffect
    data object NavigateToLogin : VerifyEmailEffect
}

class VerifyEmailViewModel(
    private val authRepository: AuthRepository,
    private val email: String
) : ViewModel(), com.example.sonam_saving.presentation.auth.VerifyEmailScreenHost {
    private val _state = MutableStateFlow(VerifyEmailState(email = email))
    override val state = _state.asStateFlow()
    
    private val _effect = Channel<VerifyEmailEffect>()
    override val effect = _effect.receiveAsFlow()
    
    override fun onIntent(intent: VerifyEmailIntent) {
        when (intent) {
            is VerifyEmailIntent.CodeChanged -> {
                val code = intent.value.take(6)
                _state.value = _state.value.copy(code = code, codeError = null)
            }
            is VerifyEmailIntent.Submit -> handleVerify()
            is VerifyEmailIntent.Resend -> handleResend()
            is VerifyEmailIntent.DismissError -> {
                _state.value = _state.value.copy(errorMessage = null)
            }
        }
    }
    
    private fun handleVerify() {
        val codeError = when {
            _state.value.code.isEmpty() -> "Code is required"
            _state.value.code.length != 6 -> "Code must be 6 digits"
            !_state.value.code.all { it.isDigit() } -> "Code must contain only digits"
            else -> null
        }
        
        if (codeError != null) {
            _state.value = _state.value.copy(codeError = codeError)
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            val result = authRepository.verifyEmail(_state.value.email, _state.value.code)
            
            when (result) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.send(VerifyEmailEffect.NavigateToHome)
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
    
    private fun handleResend() {
        if (!_state.value.canResend) return
        
        viewModelScope.launch {
            _state.value = _state.value.copy(canResend = false, resendCountdown = 60)
            authRepository.resendVerification(_state.value.email)
            
            repeat(60) {
                delay(1000)
                _state.value = _state.value.copy(resendCountdown = 59 - it)
            }
            _state.value = _state.value.copy(canResend = true, resendCountdown = 0)
        }
    }
}
