package com.example.shelflife.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Database queries for the shopping list. */
@Dao
interface ShoppingListDao {

    @Insert
    suspend fun insert(item: ShoppingListItem): Long

    @Update
    suspend fun update(item: ShoppingListItem)

    @Delete
    suspend fun delete(item: ShoppingListItem)

    /** The whole list, unchecked items first, then by name. */
    @Query("SELECT * FROM shopping_list_items ORDER BY isChecked ASC, name ASC")
    fun getAll(): Flow<List<ShoppingListItem>>

    /** How many unticked entries already have this name (case-insensitive), to avoid duplicates. */
    @Query("SELECT COUNT(*) FROM shopping_list_items WHERE isChecked = 0 AND name = :name COLLATE NOCASE")
    suspend fun countUnchecked(name: String): Int

    /** Removes everything that's been ticked off. */
    @Query("DELETE FROM shopping_list_items WHERE isChecked = 1")
    suspend fun deleteChecked()
}
