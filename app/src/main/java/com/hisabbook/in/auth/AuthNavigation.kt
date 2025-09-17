package com.hisabbook.`in`.auth

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object AuthRoutes {
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"
    const val FORGOT_PASSWORD = "auth/forgot_password"
}

@Composable
fun AuthNavigation(onUserAuthenticated: () -> Unit) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    // You would observe the authState here to automatically navigate
    // when the user becomes authenticated.
    // For example:
    // val authState by authViewModel.authState.collectAsState()
    // if (authState is AuthState.Authenticated) {
    //     onUserAuthenticated()
    // }

    NavHost(navController = navController, startDestination = AuthRoutes.LOGIN) {
        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                onLogin = { email, password ->
                    authViewModel.loginUser(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(AuthRoutes.REGISTER)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(AuthRoutes.FORGOT_PASSWORD)
                }
            )
        }
        composable(AuthRoutes.REGISTER) {
            RegistrationScreen(
                onRegister = { name, email, password ->
                    authViewModel.registerUser(name, email, password)
                }
            )
        }
        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onSendResetLink = { email ->
                    authViewModel.sendPasswordReset(email)
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
    }
}
