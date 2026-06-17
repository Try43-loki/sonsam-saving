package com.example.sonam_saving.presentation.auth.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.presentation.auth.AuthScaffold
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*

@Composable
fun LoginScreen(
    viewModel: com.example.sonam_saving.presentation.auth.LoginScreenHost,
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(initial = null)
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(effect) {
        when (effect) {
            is LoginEffect.NavigateToHome -> onNavigateToHome()
            is LoginEffect.NavigateToRegister -> onNavigateToRegister()
            is LoginEffect.NavigateToForgotPassword -> onNavigateToForgotPassword()
            else -> {}
        }
    }

    AuthScaffold(
        title = "Welcome back 👋",
        subtitle = "Sign in to keep saving with Sonsam.",
        footer = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("New here? ", color = TextOnImageMuted)
                TextButton(onClick = onNavigateToRegister, contentPadding = PaddingValues(0.dp)) {
                    Text("Create an account", color = AccentOnImage)
                }
            }
        }
    ) {
        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onIntent(LoginIntent.EmailChanged(it)) },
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
            onValueChange = { viewModel.onIntent(LoginIntent.PasswordChanged(it)) },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            isError = state.passwordError != null,
            supportingText = { state.passwordError?.let { Text(it) } },
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            trailingIcon = { PasswordVisibilityToggle(showPassword) { showPassword = !showPassword } },
            singleLine = true
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onNavigateToForgotPassword, contentPadding = PaddingValues(0.dp)) {
                Text("Forgot password?", color = AccentOnImage)
            }
        }

        Spacer(Modifier.height(8.dp))

        SonamPrimaryButton(
            text = "Login",
            onClick = { viewModel.onIntent(LoginIntent.Submit) },
            loading = state.isLoading
        )

        if (state.errorMessage != null) {
            Spacer(Modifier.height(16.dp))
            AuthErrorBanner(state.errorMessage!!) { viewModel.onIntent(LoginIntent.DismissError) }
        }
    }
}
