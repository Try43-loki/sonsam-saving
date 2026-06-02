package com.example.sonam_saving.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockAuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Same as [LoginViewModel] but uses [MockAuthRepository] so login works without a backend during UI review.
 */
class MockLoginViewModel(
    private val repository: MockAuthRepository = MockAuthRepository()
) : ViewModel(), com.example.sonam_saving.presentation.auth.LoginScreenHost {
    private val _state = MutableStateFlow(LoginState())
    override val state = _state.asStateFlow()
    private val _effect = Channel<LoginEffect>()
    override val effect = _effect.receiveAsFlow()

    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> _state.value = _state.value.copy(email = intent.value, emailError = null)
            is LoginIntent.PasswordChanged -> _state.value = _state.value.copy(password = intent.value, passwordError = null)
            LoginIntent.Submit -> submit()
            LoginIntent.DismissError -> _state.value = _state.value.copy(errorMessage = null)
        }
    }

    private fun submit() {
        if (_state.value.email.isEmpty() || _state.value.password.length < 8) {
            _state.value = _state.value.copy(errorMessage = "Enter valid email and password (8+ chars)")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            when (val result = repository.login(_state.value.email, _state.value.password)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.send(LoginEffect.NavigateToHome)
                }
                is Result.Error -> _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                else -> _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
}
