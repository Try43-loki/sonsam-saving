package com.example.sonam_saving.presentation.auth.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.ui.theme.*

@Composable
fun RegisterScreen(
    viewModel: com.example.sonam_saving.presentation.auth.RegisterScreenHost,
    onNavigateToVerify: (email: String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(null)
    var showPassword by remember { mutableStateOf(false) }
    
    LaunchedEffect(effect) {
        val currentEffect = effect
        when (currentEffect) {
            is RegisterEffect.NavigateToVerify -> onNavigateToVerify(currentEffect.email)
            RegisterEffect.NavigateToLogin -> onNavigateToLogin()
            null -> {}
        }
    }
    
    Box(modifier = Modifier.fillMaxSize().background(WarmBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Create Account", style = MaterialTheme.typography.displayMedium, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Join us today", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
            Spacer(modifier = Modifier.height(32.dp))
            
            // Full Name
            OutlinedTextField(
                value = state.fullName,
                onValueChange = { viewModel.onIntent(RegisterIntent.FullNameChanged(it)) },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                isError = state.fullNameError != null,
                supportingText = { state.fullNameError?.let { Text(it) } },
                shape = Shapes.large
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Email
            OutlinedTextField(
                value = state.email,
                onValueChange = { viewModel.onIntent(RegisterIntent.EmailChanged(it)) },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = state.emailError != null,
                supportingText = { state.emailError?.let { Text(it) } },
                shape = Shapes.large
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Password
            OutlinedTextField(
                value = state.password,
                onValueChange = { viewModel.onIntent(RegisterIntent.PasswordChanged(it)) },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (showPassword) PasswordVisualTransformation() else PasswordVisualTransformation(),
                isError = state.passwordError != null,
                supportingText = { state.passwordError?.let { Text(it) } },
                shape = Shapes.large
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Confirm Password
            OutlinedTextField(
                value = state.confirmPassword,
                onValueChange = { viewModel.onIntent(RegisterIntent.ConfirmPasswordChanged(it)) },
                label = { Text("Confirm Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                isError = state.confirmPasswordError != null,
                supportingText = { state.confirmPasswordError?.let { Text(it) } },
                shape = Shapes.large
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Phone (optional)
            OutlinedTextField(
                value = state.phone,
                onValueChange = { viewModel.onIntent(RegisterIntent.PhoneChanged(it)) },
                label = { Text("Phone (optional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = Shapes.large
            )
            Spacer(modifier = Modifier.height(32.dp))
            
            // Register Button
            Button(
                onClick = { viewModel.onIntent(RegisterIntent.Submit) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = Shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardWhite, strokeWidth = 2.dp)
                } else {
                    Text("Register", style = MaterialTheme.typography.labelLarge, color = CardWhite)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Already have an account? ", color = TextMuted)
                TextButton(onClick = onNavigateToLogin) {
                    Text("Login", color = PrimaryTeal)
                }
            }
            
            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(modifier = Modifier.fillMaxWidth(), shape = Shapes.large, colors = CardDefaults.cardColors(containerColor = ExpenseRed.copy(alpha = 0.1f))) {
                    Text(state.errorMessage!!, color = ExpenseRed, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}
