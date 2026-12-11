package com.example.shelflife.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/** Where an item is kept in the kitchen. */
enum class StorageLocation { FRIDGE, FREEZER, CUPBOARD }

/** ACTIVE while it's in the kitchen, USED or BINNED once it's gone. */
enum class ItemStatus { ACTIVE, USED, BINNED }

/**
 * One food item, stored as a row in the food_items table.
 * Used and binned items are kept (not deleted) so Waste Stats can count them.
 * [quantityRemaining] goes down with "Use some"; [dateResolved] is set when it's used or binned.
 */
@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: Double,
    val quantityRemaining: Double = quantity,
    val location: StorageLocation,
    val expiryDate: Date,
    val status: ItemStatus = ItemStatus.ACTIVE,
    val dateResolved: Date? = null,
    val notes: String? = null,
    val photoPath: String? = null,
    val price: Double? = null
)

/** A food name and how many times it has been binned, for Waste Stats. */
data class BinnedFood(val name: String, val times: Int)
