package com.example.sonam_saving.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.mock.MockAuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MockRegisterViewModel(
    private val repository: MockAuthRepository = MockAuthRepository()
) : ViewModel(), com.example.sonam_saving.presentation.auth.RegisterScreenHost {
    private val _state = MutableStateFlow(RegisterState())
    override val state = _state.asStateFlow()
    private val _effect = Channel<RegisterEffect>()
    override val effect = _effect.receiveAsFlow()

    override fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.FullNameChanged -> _state.value = _state.value.copy(fullName = intent.value)
            is RegisterIntent.EmailChanged -> _state.value = _state.value.copy(email = intent.value)
            is RegisterIntent.PasswordChanged -> _state.value = _state.value.copy(password = intent.value)
            is RegisterIntent.ConfirmPasswordChanged -> _state.value = _state.value.copy(confirmPassword = intent.value)
            is RegisterIntent.PhoneChanged -> _state.value = _state.value.copy(phone = intent.value)
            RegisterIntent.Submit -> viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true)
                when (val result = repository.register(_state.value.fullName, _state.value.email, _state.value.password, _state.value.phone)) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(isLoading = false)
                        _effect.send(RegisterEffect.NavigateToVerify(_state.value.email))
                    }
                    is Result.Error -> _state.value = _state.value.copy(isLoading = false, errorMessage = result.message)
                    else -> _state.value = _state.value.copy(isLoading = false)
                }
            }
            RegisterIntent.DismissError -> _state.value = _state.value.copy(errorMessage = null)
        }
    }
}
