package com.example.sonam_saving.presentation.auth

import com.example.sonam_saving.presentation.auth.forgot.ForgotPasswordEffect
import com.example.sonam_saving.presentation.auth.forgot.ForgotPasswordIntent
import com.example.sonam_saving.presentation.auth.forgot.ForgotPasswordState
import com.example.sonam_saving.presentation.auth.login.LoginEffect
import com.example.sonam_saving.presentation.auth.login.LoginIntent
import com.example.sonam_saving.presentation.auth.login.LoginState
import com.example.sonam_saving.presentation.auth.register.RegisterEffect
import com.example.sonam_saving.presentation.auth.register.RegisterIntent
import com.example.sonam_saving.presentation.auth.register.RegisterState
import com.example.sonam_saving.presentation.auth.verify.VerifyEmailEffect
import com.example.sonam_saving.presentation.auth.verify.VerifyEmailIntent
import com.example.sonam_saving.presentation.auth.verify.VerifyEmailState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Lets auth screens work with real or mock ViewModels during UI preview. */
interface LoginScreenHost {
    val state: StateFlow<LoginState>
    val effect: Flow<LoginEffect>
    fun onIntent(intent: LoginIntent)
}

interface RegisterScreenHost {
    val state: StateFlow<RegisterState>
    val effect: Flow<RegisterEffect>
    fun onIntent(intent: RegisterIntent)
}

interface VerifyEmailScreenHost {
    val state: StateFlow<VerifyEmailState>
    val effect: Flow<VerifyEmailEffect>
    fun onIntent(intent: VerifyEmailIntent)
}

interface ForgotPasswordScreenHost {
    val state: StateFlow<ForgotPasswordState>
    val effect: Flow<ForgotPasswordEffect>
    fun onIntent(intent: ForgotPasswordIntent)
}
