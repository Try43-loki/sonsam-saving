package com.example.sonam_saving.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sonam_saving.core.session.SessionManager
import com.example.sonam_saving.data.mock.MockUiConfig
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.presentation.auth.forgot.ForgotPasswordScreen
import com.example.sonam_saving.presentation.auth.forgot.ForgotPasswordViewModel
import com.example.sonam_saving.presentation.auth.forgot.MockForgotPasswordViewModel
import com.example.sonam_saving.presentation.auth.login.LoginScreen
import com.example.sonam_saving.presentation.auth.login.LoginViewModel
import com.example.sonam_saving.presentation.auth.login.MockLoginViewModel
import com.example.sonam_saving.presentation.auth.register.MockRegisterViewModel
import com.example.sonam_saving.presentation.auth.register.RegisterScreen
import com.example.sonam_saving.presentation.auth.register.RegisterViewModel
import com.example.sonam_saving.presentation.auth.verify.MockVerifyEmailViewModel
import com.example.sonam_saving.presentation.auth.verify.VerifyEmailScreen
import com.example.sonam_saving.presentation.auth.verify.VerifyEmailViewModel
import com.example.sonam_saving.ui.components.AppBackground

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val tokenStore = ServiceLocator.tokenStore
    val token by tokenStore.getToken().collectAsState(null)

    val startDestination = when {
        MockUiConfig.SKIP_AUTH_FOR_PREVIEW -> Routes.Main.route
        token == null -> Routes.Login.route
        else -> Routes.Main.route
    }

    AppBackground {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.Login.route) {
            if (MockUiConfig.USE_MOCK_DATA) {
                LoginScreen(
                    viewModel = viewModel { MockLoginViewModel() },
                    onNavigateToHome = { navController.navigate(Routes.Main.route) { popUpTo(0) } },
                    onNavigateToRegister = { navController.navigate(Routes.Register.route) },
                    onNavigateToForgotPassword = { navController.navigate(Routes.ForgotPassword.route) }
                )
            } else {
                val repo = ServiceLocator.authRepository
                LoginScreen(
                    viewModel = viewModel { LoginViewModel(repo) },
                    onNavigateToHome = { navController.navigate(Routes.Main.route) { popUpTo(0) } },
                    onNavigateToRegister = { navController.navigate(Routes.Register.route) },
                    onNavigateToForgotPassword = { navController.navigate(Routes.ForgotPassword.route) }
                )
            }
        }

        composable(Routes.Register.route) {
            if (MockUiConfig.USE_MOCK_DATA) {
                RegisterScreen(
                    viewModel = viewModel { MockRegisterViewModel() },
                    onNavigateToVerify = { navController.navigate("verify_email/$it") },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            } else {
                val repo = ServiceLocator.authRepository
                RegisterScreen(
                    viewModel = viewModel { RegisterViewModel(repo) },
                    onNavigateToVerify = { navController.navigate("verify_email/$it") },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.VerifyEmail.route) { entry ->
            val email = entry.arguments?.getString("email") ?: ""
            if (MockUiConfig.USE_MOCK_DATA) {
                VerifyEmailScreen(
                    viewModel = viewModel { MockVerifyEmailViewModel(email) },
                    onNavigateToHome = { navController.navigate(Routes.Main.route) { popUpTo(0) } },
                    onNavigateToLogin = { navController.navigate(Routes.Login.route) { popUpTo(0) } }
                )
            } else {
                val repo = ServiceLocator.authRepository
                VerifyEmailScreen(
                    viewModel = viewModel { VerifyEmailViewModel(repo, email) },
                    onNavigateToHome = { navController.navigate(Routes.Main.route) { popUpTo(0) } },
                    onNavigateToLogin = { navController.navigate(Routes.Login.route) { popUpTo(0) } }
                )
            }
        }

        composable(Routes.ForgotPassword.route) {
            val vm = if (MockUiConfig.USE_MOCK_DATA) {
                viewModel { MockForgotPasswordViewModel() }
            } else {
                val repo = ServiceLocator.authRepository
                viewModel { ForgotPasswordViewModel(repo) }
            }
            ForgotPasswordScreen(
                viewModel = vm,
                onNavigateToLogin = { navController.navigate(Routes.Login.route) { popUpTo(0) } }
            )
        }

        composable(Routes.Main.route) {
            MainNavigation(
                onLogout = { navController.navigate(Routes.Login.route) { popUpTo(0) } }
            )
        }
    }
    }

    LaunchedEffect(Unit) {
        SessionManager.unauthorizedEvent.collect {
            navController.navigate(Routes.Login.route) { popUpTo(0) }
        }
    }

    LaunchedEffect(token) {
        if (token != null) {
            ServiceLocator.pushRepository.registerCurrentToken()
        }
    }
}

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Register : Routes("register")
    object VerifyEmail : Routes("verify_email/{email}")
    object ForgotPassword : Routes("forgot_password")
    object Main : Routes("main")
}
