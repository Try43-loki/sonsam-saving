package com.example.sonam_saving.presentation.auth.verify

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockAuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MockVerifyEmailViewModel(
    email: String,
    private val repository: MockAuthRepository = MockAuthRepository()
) : ViewModel(), com.example.sonam_saving.presentation.auth.VerifyEmailScreenHost {
    private val _state = MutableStateFlow(VerifyEmailState(email = email))
    override val state = _state.asStateFlow()
    private val _effect = Channel<VerifyEmailEffect>()
    override val effect = _effect.receiveAsFlow()

    override fun onIntent(intent: VerifyEmailIntent) {
        when (intent) {
            is VerifyEmailIntent.CodeChanged -> _state.value = _state.value.copy(code = intent.value.take(6))
            VerifyEmailIntent.Submit -> viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true)
                when (val result = repository.verifyEmail(_state.value.email, _state.value.code)) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(isLoading = false)
                        _effect.send(VerifyEmailEffect.NavigateToHome)
                    }
                    is Result.Error -> _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                    else -> _state.value = _state.value.copy(isLoading = false)
                }
            }
            VerifyEmailIntent.Resend -> viewModelScope.launch {
                _state.value = _state.value.copy(canResend = false, resendCountdown = 60)
                repository.resendVerification(_state.value.email)
                repeat(60) {
                    delay(1000)
                    _state.value = _state.value.copy(resendCountdown = 59 - it)
                }
                _state.value = _state.value.copy(canResend = true, resendCountdown = 0)
            }
            VerifyEmailIntent.DismissError -> _state.value = _state.value.copy(errorMessage = null)
        }
    }
}
