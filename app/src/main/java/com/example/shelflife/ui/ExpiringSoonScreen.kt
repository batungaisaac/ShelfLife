package com.example.shelflife.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shelflife.data.FoodItem

@Composable
fun ExpiringSoonScreen(
    viewModel: FoodViewModel,
    onItemClick: (FoodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val items by viewModel.expiringSoonItems.collectAsStateWithLifecycle()
    val days by viewModel.warningDays.collectAsStateWithLifecycle()

    if (items.isEmpty()) {
        EmptyMessage("Nothing expiring in the next $days days", modifier)
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(items, key = { it.id }) { item ->
            FoodItemRow(item, warningDays = days, onClick = { onItemClick(item) })
            HorizontalDivider()
        }
    }
}
