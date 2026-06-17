package com.example.sonam_saving.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.sonam_saving.presentation.analytics.AnalyticsScreen
import com.example.sonam_saving.presentation.categories.CategoriesScreen
import com.example.sonam_saving.presentation.dashboard.DashboardScreen
import com.example.sonam_saving.presentation.profile.EditProfileScreen
import com.example.sonam_saving.presentation.qr.MyQrScreen
import com.example.sonam_saving.presentation.qr_scanner.ScanQrScreen
import com.example.sonam_saving.presentation.settings.NotificationSettingsScreen
import com.example.sonam_saving.presentation.settings.NotificationsScreen
import com.example.sonam_saving.presentation.settings.SettingsScreen
import com.example.sonam_saving.presentation.transaction_add.TransactionAddScreen
import com.example.sonam_saving.presentation.transaction_detail.TransactionDetailScreen
import com.example.sonam_saving.presentation.transaction_list.TransactionListScreen
import com.example.sonam_saving.presentation.transfer.TransferScreen
import com.example.sonam_saving.ui.components.SonsamBottomBar
import com.example.sonam_saving.ui.theme.*

@Composable
fun MainNavigation(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    val tabRoutes = setOf(MainRoutes.DASHBOARD, MainRoutes.TRANSACTIONS, MainRoutes.ANALYTICS, MainRoutes.SETTINGS)
    val showBottomBar = route in tabRoutes
    var showAddSheet by remember { mutableStateOf(false) }

    if (showAddSheet) {
        AddActionSheet(
            onDismiss = { showAddSheet = false },
            onAddTransaction = {
                showAddSheet = false
                navController.navigate(MainRoutes.transactionAdd("expense"))
            },
            onTransferMoney = {
                showAddSheet = false
                navController.navigate(MainRoutes.TRANSFER)
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                SonsamBottomBar(
                    currentRoute = route,
                    onHome = { navigateTab(navController, MainRoutes.DASHBOARD) },
                    onTransactions = { navigateTab(navController, MainRoutes.TRANSACTIONS) },
                    onCharts = { navigateTab(navController, MainRoutes.ANALYTICS) },
                    onMore = { navigateTab(navController, MainRoutes.SETTINGS) },
                    onAdd = { showAddSheet = true },
                    homeRoute = MainRoutes.DASHBOARD,
                    transactionsRoute = MainRoutes.TRANSACTIONS,
                    chartsRoute = MainRoutes.ANALYTICS,
                    moreRoute = MainRoutes.SETTINGS
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainRoutes.DASHBOARD,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn() + slideInHorizontally { it / 6 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() + slideInHorizontally { -it / 6 } },
            popExitTransition = { fadeOut() }
        ) {
            composable(MainRoutes.DASHBOARD) {
                DashboardScreen(
                    onMenu = { navigateTab(navController, MainRoutes.SETTINGS) },
                    onOpenNotifications = { navController.navigate(MainRoutes.NOTIFICATIONS) },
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
                    onOpenEditProfile = { navController.navigate(MainRoutes.EDIT_PROFILE) },
                    onOpenCategories = { navController.navigate(MainRoutes.CATEGORIES) },
                    onOpenTransfer = { navController.navigate(MainRoutes.TRANSFER) },
                    onOpenNotifications = { navController.navigate(MainRoutes.NOTIFICATIONS) },
                    onOpenMyQr = { navController.navigate(MainRoutes.MY_QR) }
                )
            }
            composable(MainRoutes.EDIT_PROFILE) {
                EditProfileScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(MainRoutes.CATEGORIES) {
                CategoriesScreen(onBack = { navController.popBackStack() })
            }
            composable(MainRoutes.TRANSFER) { entry ->
                val scanned by entry.savedStateHandle
                    .getStateFlow<String?>("scanned_account", null)
                    .collectAsState()
                TransferScreen(
                    onBack = { navController.popBackStack() },
                    onScanQr = { navController.navigate(MainRoutes.SCAN_QR) },
                    scannedAccount = scanned,
                    onScannedAccountConsumed = { entry.savedStateHandle["scanned_account"] = null }
                )
            }
            composable(MainRoutes.SCAN_QR) {
                ScanQrScreen(
                    onClose = { navController.popBackStack() },
                    onScanned = { account ->
                        navController.previousBackStackEntry?.savedStateHandle?.set("scanned_account", account)
                        navController.popBackStack()
                    }
                )
            }
            composable(MainRoutes.MY_QR) {
                MyQrScreen(onBack = { navController.popBackStack() })
            }
            composable(MainRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenSettings = { navController.navigate(MainRoutes.NOTIFICATION_SETTINGS) }
                )
            }
            composable(MainRoutes.NOTIFICATION_SETTINGS) {
                NotificationSettingsScreen(onBack = { navController.popBackStack() })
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddActionSheet(
    onDismiss: () -> Unit,
    onAddTransaction: () -> Unit,
    onTransferMoney: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
            Text(
                "What would you like to do?",
                style = MaterialTheme.typography.titleMedium,
                color = TextDark,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            SheetOption(
                icon = Icons.Filled.Add,
                title = "Add Transaction",
                subtitle = "Record income or an expense",
                tint = IncomeBlue,
                onClick = onAddTransaction
            )
            Spacer(Modifier.height(12.dp))
            SheetOption(
                icon = Icons.Filled.SwapHoriz,
                title = "Transfer Money",
                subtitle = "Send money to another account",
                tint = PrimaryBlue,
                onClick = onTransferMoney
            )
        }
    }
}

@Composable
private fun SheetOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RowSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(tint.copy(0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = tint)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextDark, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

private fun navigateTab(navController: androidx.navigation.NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
