package com.example.shelflife.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.shelflife.data.FoodItem
import com.example.shelflife.data.ItemStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * One food item in a list. Items expiring within [warningDays] get an orange label.
 */
@Composable
fun FoodItemRow(
    item: FoodItem,
    modifier: Modifier = Modifier,
    warningDays: Int = EXPIRING_SOON_DAYS,
    onClick: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier.fillMaxWidth().then(clickModifier),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item.photoPath?.let { PhotoThumbnail(it) }
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatQuantity(item.quantityRemaining)} · ${item.location.label()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val days = daysUntil(item.expiryDate)
            Text(
                when (item.status) {
                    ItemStatus.ACTIVE -> expiryLabel(days)
                    ItemStatus.USED -> "Used"
                    ItemStatus.BINNED -> "Binned"
                },
                style = MaterialTheme.typography.labelLarge,
                color = when {
                    item.status != ItemStatus.ACTIVE -> MaterialTheme.colorScheme.onSurfaceVariant
                    days < 0 -> MaterialTheme.colorScheme.error
                    days <= warningDays -> Color(0xFFE65100)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

// Small square photo at the start of the row. Decoded off the main thread
// so scrolling a long list doesn't stutter.
@Composable
private fun PhotoThumbnail(path: String) {
    val bitmap by produceState<ImageBitmap?>(null, path) {
        value = withContext(Dispatchers.IO) { loadThumbnail(path, 128) }
    }
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.padding(end = 12.dp).size(48.dp).clip(RoundedCornerShape(8.dp))
        )
    }
}

// Camera photos are several MB, so read them at roughly the size we need.
// Returns null if the file has gone missing.
private fun loadThumbnail(path: String, size: Int): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0) return null
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= size && bounds.outHeight / (sample * 2) >= size) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(path, options)?.asImageBitmap()
}

// Whole calendar days between today and the expiry date (negative if already expired).
fun daysUntil(date: Date): Long {
    fun startOfDay(millis: Long) = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val diff = startOfDay(date.time) - startOfDay(System.currentTimeMillis())
    return TimeUnit.MILLISECONDS.toDays(diff)
}

private fun expiryLabel(days: Long): String = when {
    days < -1 -> "Expired ${-days} days ago"
    days == -1L -> "Expired yesterday"
    days == 0L -> "Expires today"
    days == 1L -> "Expires tomorrow"
    else -> "$days days left"
}

fun formatQuantity(q: Double): String {
    // Taking 0.7 off 1 gives 0.30000000000000004, so round before showing it
    val rounded = Math.round(q * 100) / 100.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}

fun com.example.shelflife.data.StorageLocation.label(): String =
    name.lowercase().replaceFirstChar { it.uppercase() }
