package com.example.sonam_saving.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class RegisterState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)

sealed interface RegisterIntent {
    data class FullNameChanged(val value: String) : RegisterIntent
    data class EmailChanged(val value: String) : RegisterIntent
    data class PasswordChanged(val value: String) : RegisterIntent
    data class ConfirmPasswordChanged(val value: String) : RegisterIntent
    data class PhoneChanged(val value: String) : RegisterIntent
    data object Submit : RegisterIntent
    data object DismissError : RegisterIntent
}

sealed interface RegisterEffect {
    data class NavigateToVerify(val email: String) : RegisterEffect
    data object NavigateToLogin : RegisterEffect
}

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel(),
    com.example.sonam_saving.presentation.auth.RegisterScreenHost {
    private val _state = MutableStateFlow(RegisterState())
    override val state = _state.asStateFlow()
    
    private val _effect = Channel<RegisterEffect>()
    override val effect = _effect.receiveAsFlow()
    
    override fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.FullNameChanged -> {
                _state.value = _state.value.copy(fullName = intent.value, fullNameError = null)
            }
            is RegisterIntent.EmailChanged -> {
                _state.value = _state.value.copy(email = intent.value, emailError = null)
            }
            is RegisterIntent.PasswordChanged -> {
                _state.value = _state.value.copy(password = intent.value, passwordError = null)
            }
            is RegisterIntent.ConfirmPasswordChanged -> {
                _state.value = _state.value.copy(confirmPassword = intent.value, confirmPasswordError = null)
            }
            is RegisterIntent.PhoneChanged -> {
                _state.value = _state.value.copy(phone = intent.value)
            }
            is RegisterIntent.Submit -> {
                handleRegister()
            }
            is RegisterIntent.DismissError -> {
                _state.value = _state.value.copy(errorMessage = null)
            }
        }
    }
    
    private fun handleRegister() {
        val fullNameError = if (_state.value.fullName.isEmpty()) {
            "Full name is required"
        } else null
        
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
        
        val confirmPasswordError = if (_state.value.confirmPassword.isEmpty()) {
            "Confirm password is required"
        } else if (_state.value.password != _state.value.confirmPassword) {
            "Passwords don't match"
        } else null
        
        if (fullNameError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
            _state.value = _state.value.copy(
                fullNameError = fullNameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            
            val result = authRepository.register(
                _state.value.fullName,
                _state.value.email,
                _state.value.password,
                _state.value.phone.takeIf { it.isNotEmpty() }
            )
            
            when (result) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.send(RegisterEffect.NavigateToVerify(_state.value.email))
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
                        errorMessage = "Session expired. Please try again."
                    )
                }
                is Result.Loading -> {}
            }
        }
    }
}
