package com.example.sonam_saving.presentation.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.Category
import com.example.sonam_saving.domain.model.CategoryType
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons

private enum class CategoryFilter(val label: String) {
    ALL("All"), INCOME("Income"), EXPENSE("Expense")
}

@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    viewModel: CategoriesViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(CategoryFilter.ALL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextOnImage)
            }
            Text(
                "Categories",
                style = MaterialTheme.typography.headlineSmall,
                color = TextOnImage,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(16.dp))
        FilterTabs(selected = filter, onSelect = { filter = it })

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            val income = state.items.filter { it.type == CategoryType.INCOME }
            val expense = state.items.filter { it.type == CategoryType.EXPENSE }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp)
            ) {
                if (filter != CategoryFilter.EXPENSE && income.isNotEmpty()) {
                    item { SectionLabel("Income", income.size) }
                    items(income, key = { it.id }) { CategoryRow(it) }
                }
                if (filter != CategoryFilter.INCOME && expense.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(if (filter == CategoryFilter.ALL) 8.dp else 0.dp))
                        SectionLabel("Expense", expense.size)
                    }
                    items(expense, key = { it.id }) { CategoryRow(it) }
                }
            }
        }
    }
}

@Composable
private fun FilterTabs(selected: CategoryFilter, onSelect: (CategoryFilter) -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, shape)
            .padding(4.dp)
    ) {
        CategoryFilter.entries.forEach { f ->
            val isSelected = f == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) PrimaryBlue else Color.Transparent)
                    .clickable { onSelect(f) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    f.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.White else TextOnImageMuted,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(label: String, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)) {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = TextOnImageMuted,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(CircleShape)
                .background(GlassFill)
                .padding(horizontal = 8.dp, vertical = 1.dp)
        ) {
            Text("$count", style = MaterialTheme.typography.labelSmall, color = TextOnImageMuted)
        }
    }
}

@Composable
private fun CategoryRow(cat: Category) {
    val accent = if (cat.type == CategoryType.INCOME) IncomeBlue else ExpenseRed
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(CategoryIcons.emojiFor(cat.name), style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                cat.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Spacer(Modifier.height(2.dp))
            Text(
                cat.type.name.lowercase().replaceFirstChar { it.titlecase() },
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}
