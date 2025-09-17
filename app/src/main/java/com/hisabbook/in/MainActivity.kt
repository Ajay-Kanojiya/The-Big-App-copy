package com.hisabbook.`in`

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.hisabbook.`in`.auth.AuthNavigation
import com.hisabbook.`in`.core.MainAppNavigation
import com.hisabbook.`in`.ui.theme.HisabBookTheme

object AppRoutes {
    const val AUTH = "auth"
    const val MAIN = "main"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisabBookTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val startDestination = if (currentUser != null) AppRoutes.MAIN else AppRoutes.AUTH

    NavHost(navController = navController, startDestination = startDestination) {
        composable(AppRoutes.AUTH) {
            AuthNavigation(onUserAuthenticated = {
                navController.navigate(AppRoutes.MAIN) {
                    // Pop everything up to the start destination off the back stack
                    // to prevent the user from going back to the auth flow.
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            })
        }
        composable(AppRoutes.MAIN) {
            MainAppNavigation()
        }
    }
}