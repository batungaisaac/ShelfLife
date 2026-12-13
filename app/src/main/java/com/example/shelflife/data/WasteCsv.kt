package com.example.shelflife.data

import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Turns binned items into CSV text so they can be shared and opened in a spreadsheet.
 * One row per item: name, location, date binned, how much was left, and the price.
 */
object WasteCsv {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun build(items: List<FoodItem>): String = buildString {
        appendLine("Name,Location,Date binned,Quantity left,Price")
        for (item in items) {
            val date = item.dateResolved?.let { dateFormat.format(it) } ?: ""
            val price = item.price?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            appendLine(
                listOf(escape(item.name), item.location.name, date, item.quantityRemaining.toString(), price)
                    .joinToString(",")
            )
        }
    }

    // Names with commas, quotes or line breaks get wrapped in quotes,
    // and any quotes inside are doubled, as the CSV format expects.
    private fun escape(text: String): String =
        if (text.any { it == ',' || it == '"' || it == '\n' }) "\"" + text.replace("\"", "\"\"") + "\""
        else text
}
