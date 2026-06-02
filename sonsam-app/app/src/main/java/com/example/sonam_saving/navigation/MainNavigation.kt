package com.example.sonam_saving.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.sonam_saving.presentation.analytics.AnalyticsScreen
import com.example.sonam_saving.presentation.categories.CategoriesScreen
import com.example.sonam_saving.presentation.dashboard.DashboardScreen
import com.example.sonam_saving.presentation.settings.NotificationsScreen
import com.example.sonam_saving.presentation.settings.SettingsScreen
import com.example.sonam_saving.presentation.transaction_add.TransactionAddScreen
import com.example.sonam_saving.presentation.transaction_detail.TransactionDetailScreen
import com.example.sonam_saving.presentation.transaction_list.TransactionListScreen
import com.example.sonam_saving.presentation.transfer.TransferScreen
import com.example.sonam_saving.ui.theme.*

/**
 * Logged-in shell: bottom tabs + FAB. Detail routes hide the bar.
 */
@Composable
fun MainNavigation(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    val tabRoutes = setOf(MainRoutes.DASHBOARD, MainRoutes.TRANSACTIONS, MainRoutes.ANALYTICS, MainRoutes.SETTINGS)
    val showBottomBar = route in tabRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = WarmBg,
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = { navController.navigate(MainRoutes.transactionAdd("expense")) },
                    modifier = Modifier.shadow(12.dp, CircleShape),
                    shape = CircleShape,
                    containerColor = PrimaryTeal
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add transaction", tint = CardWhite)
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = CardWhite) {
                    val tabs = listOf(
                        Triple("Home", MainRoutes.DASHBOARD, Icons.Filled.Home to Icons.Outlined.Home),
                        Triple("Trans.", MainRoutes.TRANSACTIONS, Icons.Outlined.Receipt to Icons.Outlined.Receipt),
                        Triple("Charts", MainRoutes.ANALYTICS, Icons.Outlined.BarChart to Icons.Outlined.BarChart),
                        Triple("More", MainRoutes.SETTINGS, Icons.Outlined.MoreHoriz to Icons.Outlined.MoreHoriz)
                    )
                    tabs.forEach { (label, tabRoute, icons) ->
                        val selected = route == tabRoute
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tabRoute) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) icons.first else icons.second,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainRoutes.DASHBOARD,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn() + slideInHorizontally { it / 5 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() + slideInHorizontally { -it / 5 } },
            popExitTransition = { fadeOut() }
        ) {
            composable(MainRoutes.DASHBOARD) {
                DashboardScreen(
                    onAddIncome = { navController.navigate(MainRoutes.transactionAdd("income")) },
                    onAddExpense = { navController.navigate(MainRoutes.transactionAdd("expense")) },
                    onTransactionClick = { navController.navigate(MainRoutes.transactionDetail(it)) }
                )
            }
            composable(MainRoutes.TRANSACTIONS) {
                TransactionListScreen(onTransactionClick = { navController.navigate(MainRoutes.transactionDetail(it)) })
            }
            composable(MainRoutes.ANALYTICS) { AnalyticsScreen() }
            composable(MainRoutes.SETTINGS) {
                SettingsScreen(
                    onLogout = onLogout,
                    onOpenCategories = { navController.navigate(MainRoutes.CATEGORIES) },
                    onOpenTransfer = { navController.navigate(MainRoutes.TRANSFER) },
                    onOpenNotifications = { navController.navigate(MainRoutes.NOTIFICATIONS) }
                )
            }
            composable(MainRoutes.CATEGORIES) {
                CategoriesScreen(onBack = { navController.popBackStack() })
            }
            composable(MainRoutes.TRANSFER) {
                TransferScreen(onBack = { navController.popBackStack() })
            }
            composable(MainRoutes.NOTIFICATIONS) {
                NotificationsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = MainRoutes.TRANSACTION_DETAIL,
                arguments = listOf(navArgument("transactionId") { defaultValue = "" })
            ) { e ->
                TransactionDetailScreen(
                    transactionId = e.arguments?.getString("transactionId").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(MainRoutes.transactionEdit(it)) }
                )
            }
            composable(
                route = MainRoutes.TRANSACTION_ADD,
                arguments = listOf(navArgument("type") { defaultValue = "expense" })
            ) { e ->
                TransactionAddScreen(
                    prefilledType = e.arguments?.getString("type"),
                    transactionId = null,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = MainRoutes.TRANSACTION_EDIT,
                arguments = listOf(navArgument("transactionId") { defaultValue = "" })
            ) { e ->
                TransactionAddScreen(
                    prefilledType = null,
                    transactionId = e.arguments?.getString("transactionId"),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}
