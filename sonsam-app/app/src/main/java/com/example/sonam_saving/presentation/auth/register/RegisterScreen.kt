package com.example.sonam_saving.presentation.auth.register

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
import com.example.sonam_saving.ui.components.*

@Composable
fun RegisterScreen(
    viewModel: com.example.sonam_saving.presentation.auth.RegisterScreenHost,
    onNavigateToVerify: (email: String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(null)
    var showPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(effect) {
        when (val current = effect) {
            is RegisterEffect.NavigateToVerify -> onNavigateToVerify(current.email)
            RegisterEffect.NavigateToLogin -> onNavigateToLogin()
            null -> {}
        }
    }

    AuthScaffold(
        title = "Create account",
        subtitle = "We'll email a 6-digit code to verify you.",
        backLabel = "Back to login",
        onBack = onNavigateToLogin
    ) {
        OutlinedTextField(
            value = state.fullName,
            onValueChange = { viewModel.onIntent(RegisterIntent.FullNameChanged(it)) },
            label = { Text("Full name") },
            modifier = Modifier.fillMaxWidth(),
            isError = state.fullNameError != null,
            supportingText = { state.fullNameError?.let { Text(it) } },
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onIntent(RegisterIntent.EmailChanged(it)) },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = state.emailError != null,
            supportingText = { state.emailError?.let { Text(it) } },
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.onIntent(RegisterIntent.PasswordChanged(it)) },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            isError = state.passwordError != null,
            supportingText = { state.passwordError?.let { Text(it) } },
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            trailingIcon = { PasswordVisibilityToggle(showPassword) { showPassword = !showPassword } },
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.confirmPassword,
            onValueChange = { viewModel.onIntent(RegisterIntent.ConfirmPasswordChanged(it)) },
            label = { Text("Confirm password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
            isError = state.confirmPasswordError != null,
            supportingText = { state.confirmPasswordError?.let { Text(it) } },
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            trailingIcon = { PasswordVisibilityToggle(showConfirm) { showConfirm = !showConfirm } },
            singleLine = true
        )

        Spacer(Modifier.height(20.dp))

        SonamPrimaryButton(
            text = "Register",
            onClick = { viewModel.onIntent(RegisterIntent.Submit) },
            loading = state.isLoading
        )

        state.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            AuthErrorBanner(it) { viewModel.onIntent(RegisterIntent.DismissError) }
        }
    }
}
