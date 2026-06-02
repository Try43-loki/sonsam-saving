package com.example.sonam_saving.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.data.local.TokenStore
import com.example.sonam_saving.data.remote.RetrofitClient
import com.example.sonam_saving.data.repository.AuthRepository
import com.example.sonam_saving.ui.theme.PrimaryTeal
import com.example.sonam_saving.ui.theme.TextDark
import com.example.sonam_saving.ui.theme.WarmBg
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(containerColor = WarmBg) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Transactions") },
                    label = { Text("Transactions") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.MoreVert, contentDescription = "More") },
                    label = { Text("More") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> DashboardTabContent(Modifier.padding(padding))
            1 -> TransactionsTabContent(Modifier.padding(padding))
            2 -> MoreTabContent(Modifier.padding(padding)) {
                scope.launch {
                    val tokenStore = TokenStore(context)
                    val authRepository = AuthRepository(
                        RetrofitClient(context).getAuthApiService(),
                        tokenStore
                    )
                    authRepository.logout()
                    onLogout()
                }
            }
        }
    }
}

@Composable
private fun DashboardTabContent(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmBg),
        contentAlignment = Alignment.Center
    ) {
        Text("Dashboard (Coming Soon)", style = MaterialTheme.typography.titleLarge, color = TextDark)
    }
}

@Composable
private fun TransactionsTabContent(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmBg),
        contentAlignment = Alignment.Center
    ) {
        Text("Transactions (Coming Soon)", style = MaterialTheme.typography.titleLarge, color = TextDark)
    }
}

@Composable
private fun MoreTabContent(modifier: Modifier, onLogoutClick: () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = onLogoutClick,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
        ) {
            Text("Logout", color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}
