package com.example.sonam_saving.presentation.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons

/**
 * Manage categories — protected Transfer In/Out hide edit/delete (API returns 403).
 */
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    viewModel: CategoriesViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Categories", style = MaterialTheme.typography.headlineMedium)
        }

        if (state.isLoading) {
            CircularProgressIndicator(color = PrimaryTeal)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = state.items, key = { it.id }) { cat ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(CategoryIcons.emojiFor(cat.name), style = MaterialTheme.typography.headlineMedium)
                            Text(cat.name, style = MaterialTheme.typography.titleMedium)
                            Text(cat.type.name.lowercase(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            if (!cat.isProtected) {
                                Row {
                                    IconButton(onClick = { /* UI preview — wire PUT later */ }) {
                                        Icon(Icons.Outlined.Edit, null, tint = PrimaryTeal)
                                    }
                                    IconButton(onClick = { /* UI preview — wire DELETE later */ }) {
                                        Icon(Icons.Outlined.Delete, null, tint = ExpenseRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
