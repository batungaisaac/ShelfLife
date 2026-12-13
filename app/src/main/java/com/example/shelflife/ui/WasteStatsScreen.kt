package com.example.shelflife.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shelflife.data.BinnedFood
import com.example.shelflife.data.FoodItem
import com.example.shelflife.data.WasteCsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

private val UsedColor = Color(0xFF2E7D32)
private val BinnedColor = Color(0xFFC62828)

/**
 * Waste Stats tab: this month's used vs binned counts, a six-month chart, a split bar,
 * how much money the binned food cost, and the foods binned most often.
 */
@Composable
fun WasteStatsScreen(viewModel: WasteStatsViewModel, modifier: Modifier = Modifier) {
    val stats by viewModel.thisMonth.collectAsStateWithLifecycle()
    val wasted by viewModel.wastedThisMonth.collectAsStateWithLifecycle()
    val bars by viewModel.lastSixMonths.collectAsStateWithLifecycle()
    val mostBinned by viewModel.mostBinned.collectAsStateWithLifecycle()
    val binned by viewModel.binnedItems.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val month = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(viewModel.monthStart)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(month, style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CountCard("Used", stats.used, UsedColor, Modifier.weight(1f))
            CountCard("Binned", stats.binned, BinnedColor, Modifier.weight(1f))
        }

        SixMonthChart(bars)
        MostBinnedCard(mostBinned)

        if (binned.isNotEmpty()) {
            OutlinedButton(onClick = { scope.launch { shareWasteCsv(context, binned) } }) {
                Text("Export binned items (CSV)")
            }
        }

        if (stats.total == 0) {
            Text(
                "Nothing used or binned yet this month.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }

        // One bar split into used (green) and binned (red).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            if (stats.used > 0) {
                Box(Modifier.weight(stats.used.toFloat()).fillMaxHeight().background(UsedColor))
            }
            if (stats.binned > 0) {
                Box(Modifier.weight(stats.binned.toFloat()).fillMaxHeight().background(BinnedColor))
            }
        }

        val wastedPercent = stats.binned * 100 / stats.total
        Text(
            "$wastedPercent% of what left your kitchen this month was binned.",
            style = MaterialTheme.typography.bodyLarge
        )

        // Hidden when nothing binned had a price, rather than showing a zero.
        if (wasted > 0) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Wasted this month", style = MaterialTheme.typography.labelLarge)
                    Text(
                        NumberFormat.getCurrencyInstance().format(wasted),
                        style = MaterialTheme.typography.headlineMedium,
                        color = BinnedColor
                    )
                }
            }
        }
    }
}

@Composable
private fun CountCard(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(count.toString(), style = MaterialTheme.typography.displayMedium, color = color)
        }
    }
}

// All-time, so it shows even in a month where nothing has been binned yet.
@Composable
private fun MostBinnedCard(foods: List<BinnedFood>) {
    if (foods.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Most binned", style = MaterialTheme.typography.labelLarge)
            foods.forEach { food ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(food.name, style = MaterialTheme.typography.bodyLarge)
                    Text("${food.times}×", color = BinnedColor)
                }
            }
        }
    }
}

/** Stacked bars for the last six months: green for used, red for binned on top. */
@Composable
private fun SixMonthChart(bars: List<MonthBar>) {
    val max = bars.maxOfOrNull { it.used + it.binned } ?: 0
    if (max == 0) return
    // Tallest month gets 100dp, the rest scale from that.
    val unit = 100.dp / max
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Last six months", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().height(140.dp).padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                bars.forEach { bar ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.width(20.dp).height(unit * bar.binned).background(BinnedColor))
                        Box(Modifier.width(20.dp).height(unit * bar.used).background(UsedColor))
                        Text(bar.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

// Writes the CSV into the app cache (off the main thread) and opens the share sheet.
private suspend fun shareWasteCsv(context: Context, items: List<FoodItem>) {
    val file = withContext(Dispatchers.IO) {
        File(context.cacheDir, "exports").apply { mkdirs() }
            .resolve("binned_items.csv").apply { writeText(WasteCsv.build(items)) }
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Share binned items"))
}
