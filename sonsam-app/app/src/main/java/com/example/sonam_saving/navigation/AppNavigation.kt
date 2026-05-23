package com.example.sonam_saving.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.sonam_saving.presentation.analytics.AnalyticsScreen
import com.example.sonam_saving.presentation.analytics.AnalyticsViewModel
import com.example.sonam_saving.presentation.categories.CategoriesScreen
import com.example.sonam_saving.presentation.categories.CategoriesViewModel
import com.example.sonam_saving.presentation.dashboard.DashboardScreen
import com.example.sonam_saving.presentation.dashboard.DashboardViewModel
import com.example.sonam_saving.presentation.qr_scanner.QrScannerScreen
import com.example.sonam_saving.presentation.qr_scanner.QrScannerViewModel
import com.example.sonam_saving.presentation.settings.SettingsScreen
import com.example.sonam_saving.presentation.settings.SettingsViewModel
import com.example.sonam_saving.presentation.transaction_list.TransactionListScreen
import com.example.sonam_saving.presentation.transaction_list.TransactionListViewModel
import com.example.sonam_saving.presentation.transaction_management.TransactionManagementScreen
import com.example.sonam_saving.presentation.transaction_management.TransactionManagementViewModel

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val selectedTabIndex = remember { mutableIntStateOf(0) }

    val navItems = listOf(
        BottomNavItem("Dashboard", Icons.Default.Home, "dashboard"),
        BottomNavItem("Transactions", Icons.Default.ShoppingCart, "transaction_list"),
        BottomNavItem("Add", Icons.Default.Add, "transaction_management"),
        BottomNavItem("Analytics", Icons.Default.Info, "analytics"),
        BottomNavItem("Scan", Icons.Default.Star, "qr_scanner"),
        BottomNavItem("Settings", Icons.Default.Settings, "settings")
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTabIndex.intValue == index,
                        onClick = { selectedTabIndex.intValue = index },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        label = { Text(item.title) }
                    )
                }
            }
        }
    ) { paddingValues ->
        when (selectedTabIndex.intValue) {
            0 -> DashboardScreen(
                viewModel = DashboardViewModel(),
                modifier = Modifier.padding(paddingValues)
            )
            1 -> TransactionListScreen(
                viewModel = TransactionListViewModel(),
                modifier = Modifier.padding(paddingValues)
            )
            2 -> TransactionManagementScreen(
                viewModel = TransactionManagementViewModel(),
                modifier = Modifier.padding(paddingValues)
            )
            3 -> AnalyticsScreen(
                viewModel = AnalyticsViewModel(),
                modifier = Modifier.padding(paddingValues)
            )
            4 -> QrScannerScreen(
                viewModel = QrScannerViewModel(),
                modifier = Modifier.padding(paddingValues)
            )
            5 -> SettingsScreen(
                viewModel = SettingsViewModel(),
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}
