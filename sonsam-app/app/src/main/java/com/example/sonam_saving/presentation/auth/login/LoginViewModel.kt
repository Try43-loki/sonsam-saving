package com.example.sonam_saving.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null
)

sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
    data object DismissError : LoginIntent
}

sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToRegister : LoginEffect
    data object NavigateToForgotPassword : LoginEffect
    data class ShowError(val message: String) : LoginEffect
}

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel(), com.example.sonam_saving.presentation.auth.LoginScreenHost {
    private val _state = MutableStateFlow(LoginState())
    override val state = _state.asStateFlow()
    
    private val _effect = Channel<LoginEffect>()
    override val effect = _effect.receiveAsFlow()
    
    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> {
                _state.value = _state.value.copy(email = intent.value, emailError = null)
            }
            is LoginIntent.PasswordChanged -> {
                _state.value = _state.value.copy(password = intent.value, passwordError = null)
            }
            is LoginIntent.Submit -> {
                handleLogin()
            }
            is LoginIntent.DismissError -> {
                _state.value = _state.value.copy(errorMessage = null)
            }
        }
    }
    
    private fun handleLogin() {
        // Validation
        val emailError = if (_state.value.email.isEmpty()) {
            "Email is required"
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(_state.value.email).matches()) {
            "Invalid email address"
        } else null
        
        val passwordError = if (_state.value.password.isEmpty()) {
            "Password is required"
        } else if (_state.value.password.length < 8) {
            "Password must be at least 8 characters"
        } else null
        
        if (emailError != null || passwordError != null) {
            _state.value = _state.value.copy(
                emailError = emailError,
                passwordError = passwordError
            )
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            
            val result = authRepository.login(_state.value.email, _state.value.password)
            
            when (result) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.send(LoginEffect.NavigateToHome)
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Result.Unauthorized -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = "Session expired. Please login again."
                    )
                }
                is Result.Loading -> {
                    // Already handled by isLoading flag
                }
            }
        }
    }
}
