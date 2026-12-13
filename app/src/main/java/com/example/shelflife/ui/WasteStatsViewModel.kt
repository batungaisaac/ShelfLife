package com.example.shelflife.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shelflife.data.AppDatabase
import com.example.shelflife.data.BinnedFood
import com.example.shelflife.data.FoodRepository
import com.example.shelflife.data.FoodItem
import com.example.shelflife.data.ItemStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Used and binned counts for one month of the chart, e.g. "Mar". */
data class MonthBar(val label: String, val used: Int, val binned: Int)

data class MonthStats(val used: Int = 0, val binned: Int = 0) {
    val total: Int get() = used + binned
}

/**
 * Numbers for the Waste Stats screen: how many items were used or binned this month,
 * and roughly how much money the binned ones cost.
 */
class WasteStatsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FoodRepository(
        AppDatabase.getDatabase(application).foodItemDao()
    )

    // Midnight on the 1st of the current month.
    val monthStart: Date = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.time

    val thisMonth: StateFlow<MonthStats> = combine(
        repository.countResolvedSince(ItemStatus.USED, monthStart),
        repository.countResolvedSince(ItemStatus.BINNED, monthStart)
    ) { used, binned -> MonthStats(used, binned) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonthStats())

    // Only the part that was left when it was binned counts, so half a loaf
    // binned costs half its price.
    val wastedThisMonth: StateFlow<Double> = repository.pricedBinnedSince(monthStart)
        .map { items ->
            items.sumOf { item ->
                val price = item.price ?: 0.0
                if (item.quantity > 0) price * item.quantityRemaining / item.quantity else price
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    // Top five foods that end up in the bin.
    val mostBinned: StateFlow<List<BinnedFood>> = repository.mostBinned(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Every binned item, for the CSV export.
    val binnedItems: StateFlow<List<FoodItem>> = repository.byStatus(ItemStatus.BINNED)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // The last six months, oldest first, ending with this month.
    val lastSixMonths: StateFlow<List<MonthBar>> = Calendar.getInstance().apply {
        time = monthStart
        add(Calendar.MONTH, -5)
    }.time.let { start ->
        repository.resolvedSince(start).map { items -> groupByMonth(start, items) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun groupByMonth(start: Date, items: List<FoodItem>): List<MonthBar> {
        val cal = Calendar.getInstance()
        // Month key like 2026 * 12 + month, so December and January sort correctly.
        fun key(date: Date): Int {
            cal.time = date
            return cal.get(Calendar.YEAR) * 12 + cal.get(Calendar.MONTH)
        }
        val byMonth = items.filter { it.dateResolved != null }.groupBy { key(it.dateResolved!!) }
        return List(6) { i ->
            cal.time = start
            cal.add(Calendar.MONTH, i)
            val label = cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.getDefault()) ?: ""
            val month = byMonth[key(cal.time)].orEmpty()
            MonthBar(label, month.count { it.status == ItemStatus.USED }, month.count { it.status == ItemStatus.BINNED })
        }
    }
}
