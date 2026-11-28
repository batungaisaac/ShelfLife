package com.example.shelflife.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shelflife.ui.theme.DustyPink
import com.example.shelflife.ui.theme.Midnight

// Shown on Home when the phone is close to the saved supermarket.
@Composable
fun NearSupermarketBanner(have: List<String>, toBuy: List<String>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = DustyPink, contentColor = Midnight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("You're near your supermarket", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Already have: ${shortList(have, "nothing")}", modifier = Modifier.padding(top = 8.dp))
            Text("On your list: ${shortList(toBuy, "nothing to buy")}", modifier = Modifier.padding(top = 4.dp))
        }
    }
}

// "Milk, Bread, Eggs and 4 more", so the banner stays short.
private fun shortList(names: List<String>, empty: String, max: Int = 3): String = when {
    names.isEmpty() -> empty
    names.size <= max -> names.joinToString(", ")
    else -> names.take(max).joinToString(", ") + " and ${names.size - max} more"
}
