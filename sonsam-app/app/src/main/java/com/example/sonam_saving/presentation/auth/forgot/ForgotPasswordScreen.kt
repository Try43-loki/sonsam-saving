package com.example.sonam_saving.presentation.auth.forgot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.presentation.auth.AuthScaffold
import com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost
import com.example.sonam_saving.ui.components.*

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordScreenHost,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(null)
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(effect) {
        if (effect is ForgotPasswordEffect.NavigateToLogin) onNavigateToLogin()
    }

    val (title, subtitle) = when (state.step) {
        1 -> "Reset password" to "We'll send a code to your email."
        2 -> "Enter code" to "Check your inbox for the 6-digit code."
        else -> "New password" to "Choose a strong new password."
    }

    AuthScaffold(
        title = title,
        subtitle = subtitle,
        backLabel = if (state.step > 1) "Back" else "Back to login",
        onBack = {
            if (state.step > 1) viewModel.onIntent(ForgotPasswordIntent.GoBack) else onNavigateToLogin()
        }
    ) {
        when (state.step) {
            1 -> Step1Email(state, viewModel)
            2 -> Step2Code(state, viewModel)
            else -> Step3Password(
                state, viewModel, showNewPassword, showConfirm,
                { showNewPassword = !showNewPassword }, { showConfirm = !showConfirm }
            )
        }

        state.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            AuthErrorBanner(it) { viewModel.onIntent(ForgotPasswordIntent.DismissError) }
        }
    }
}

@Composable
private fun Step1Email(state: ForgotPasswordState, viewModel: ForgotPasswordScreenHost) {
    OutlinedTextField(
        value = state.email,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.EmailChanged(it)) },
        label = { Text("Email") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = SonamFieldShape,
        colors = sonamTextFieldColors(),
        singleLine = true
    )
    Spacer(Modifier.height(20.dp))
    SonamPrimaryButton(
        text = "Send code",
        onClick = { viewModel.onIntent(ForgotPasswordIntent.RequestReset) },
        enabled = state.email.isNotEmpty(),
        loading = state.isLoading
    )
}

@Composable
private fun Step2Code(state: ForgotPasswordState, viewModel: ForgotPasswordScreenHost) {
    SonamOtpInput(
        value = state.resetCode,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.CodeChanged(it)) }
    )
    Spacer(Modifier.height(20.dp))
    SonamPrimaryButton(
        text = "Continue",
        onClick = { viewModel.onIntent(ForgotPasswordIntent.SubmitCode) },
        enabled = state.resetCode.length == 6,
        loading = state.isLoading
    )
}

@Composable
private fun Step3Password(
    state: ForgotPasswordState,
    viewModel: ForgotPasswordScreenHost,
    showNew: Boolean,
    showConfirm: Boolean,
    onToggleNew: () -> Unit,
    onToggleConfirm: () -> Unit
) {
    OutlinedTextField(
        value = state.newPassword,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.PasswordChanged(it)) },
        label = { Text("New password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
        shape = SonamFieldShape,
        colors = sonamTextFieldColors(),
        trailingIcon = { PasswordVisibilityToggle(showNew, onToggleNew) },
        singleLine = true
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.confirmPassword,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.ConfirmPasswordChanged(it)) },
        label = { Text("Confirm password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
        shape = SonamFieldShape,
        colors = sonamTextFieldColors(),
        trailingIcon = { PasswordVisibilityToggle(showConfirm, onToggleConfirm) },
        singleLine = true
    )
    Spacer(Modifier.height(20.dp))
    SonamPrimaryButton(
        text = "Reset password",
        onClick = { viewModel.onIntent(ForgotPasswordIntent.SubmitReset) },
        loading = state.isLoading
    )
}
