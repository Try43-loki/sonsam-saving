package com.example.sonam_saving.presentation.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockAuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MockForgotPasswordViewModel(
    private val repository: MockAuthRepository = MockAuthRepository()
) : ViewModel(), com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost {
    private val _state = MutableStateFlow(ForgotPasswordState())
    override val state = _state.asStateFlow()
    private val _effect = Channel<ForgotPasswordEffect>()
    override val effect = _effect.receiveAsFlow()

    override fun onIntent(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.EmailChanged -> _state.value = _state.value.copy(email = intent.value)
            is ForgotPasswordIntent.CodeChanged -> _state.value = _state.value.copy(resetCode = intent.value.take(6))
            ForgotPasswordIntent.SubmitCode -> {
                if (_state.value.resetCode.length != 6) {
                    _state.value = _state.value.copy(errorMessage = "Code must be 6 digits")
                } else {
                    _state.value = _state.value.copy(step = 3, errorMessage = null)
                }
            }
            is ForgotPasswordIntent.PasswordChanged -> _state.value = _state.value.copy(newPassword = intent.value)
            is ForgotPasswordIntent.ConfirmPasswordChanged -> _state.value = _state.value.copy(confirmPassword = intent.value)
            ForgotPasswordIntent.RequestReset -> viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true)
                when (val result = repository.forgotPassword(_state.value.email)) {
                    is Result.Success -> _state.value = _state.value.copy(isLoading = false, step = 2)
                    is Result.Error -> _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                    else -> _state.value = _state.value.copy(isLoading = false)
                }
            }
            ForgotPasswordIntent.SubmitReset -> viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true)
                when (val result = repository.resetPassword(_state.value.email, _state.value.resetCode, _state.value.newPassword)) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(isLoading = false)
                        _effect.send(ForgotPasswordEffect.NavigateToLogin)
                    }
                    is Result.Error -> _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                    else -> _state.value = _state.value.copy(isLoading = false)
                }
            }
            ForgotPasswordIntent.DismissError -> _state.value = _state.value.copy(errorMessage = null)
            ForgotPasswordIntent.GoBack -> if (_state.value.step > 1) _state.value = _state.value.copy(step = _state.value.step - 1)
        }
    }
}
