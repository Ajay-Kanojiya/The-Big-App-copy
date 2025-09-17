package com.hisabbook.`in`.core

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hisabbook.`in`.customers.CustomerListScreen
import com.hisabbook.`in`.dashboard.DashboardScreen
import com.hisabbook.`in`.invoices.InvoiceScreen
import com.hisabbook.`in`.orders.NewOrderScreen
import com.hisabbook.`in`.services.ServiceListScreen

sealed class MainScreen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : MainScreen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Customers : MainScreen("customers", "Customers", Icons.Default.People)
    object Services : MainScreen("services", "Services", Icons.Default.Style)
    object Invoices : MainScreen("invoices", "Invoices", Icons.Default.Receipt)
    object NewOrder : MainScreen("new_order", "New Order", Icons.Default.AddShoppingCart)
}

val mainScreens = listOf(
    MainScreen.Dashboard,
    MainScreen.Customers,
    MainScreen.NewOrder,
    MainScreen.Services,
    MainScreen.Invoices
)

@Composable
fun MainAppNavigation() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                mainScreens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = MainScreen.Dashboard.route, Modifier.padding(innerPadding)) {
            composable(MainScreen.Dashboard.route) { DashboardScreen() }
            composable(MainScreen.Customers.route) { CustomerListScreen() }
            composable(MainScreen.Services.route) { ServiceListScreen() }
            composable(MainScreen.Invoices.route) { InvoiceScreen() }
            composable(MainScreen.NewOrder.route) { NewOrderScreen(onOrderSaved = {
                navController.navigate(MainScreen.Dashboard.route) { popUpTo(MainScreen.Dashboard.route) { inclusive = true } }
            }) }
        }
    }
}
