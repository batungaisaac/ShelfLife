package com.example.shelflife.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * Database queries for food items. Lists come back as a Flow so the screens update
 * on their own when the table changes; one-off calls are suspend functions.
 */
@Dao
interface FoodItemDao {

    @Insert
    suspend fun insert(item: FoodItem): Long

    @Update
    suspend fun update(item: FoodItem)

    @Delete
    suspend fun delete(item: FoodItem)

    /** A single item for the edit form, or null if it's gone. */
    @Query("SELECT * FROM food_items WHERE id = :id")
    suspend fun getById(id: Long): FoodItem?

    @Query("SELECT * FROM food_items ORDER BY expiryDate ASC")
    fun getAll(): Flow<List<FoodItem>>

    /** Everything still in the kitchen, soonest expiry first. */
    @Query("SELECT * FROM food_items WHERE status = 'ACTIVE' ORDER BY expiryDate ASC")
    fun getAllActive(): Flow<List<FoodItem>>

    // Active items expiring between now and N days from now (already expired items included).
    // expiryDate is stored in milliseconds, strftime('%s') gives seconds.
    @Query(
        """
        SELECT * FROM food_items
        WHERE status = 'ACTIVE'
          AND expiryDate <= (strftime('%s', 'now') + :days * 86400) * 1000
        ORDER BY expiryDate ASC
        """
    )
    fun getExpiringWithin(days: Int): Flow<List<FoodItem>>

    // Same window as above, but a one-off count for the daily reminder.
    @Query(
        """
        SELECT COUNT(*) FROM food_items
        WHERE status = 'ACTIVE'
          AND expiryDate <= (strftime('%s', 'now') + :days * 86400) * 1000
        """
    )
    suspend fun countExpiringWithin(days: Int): Int

    /** Used or binned items, most recent first. */
    @Query("SELECT * FROM food_items WHERE status = :status ORDER BY dateResolved DESC")
    fun getByStatus(status: ItemStatus): Flow<List<FoodItem>>

    // Items marked with this status on or after the given date.
    @Query("SELECT COUNT(*) FROM food_items WHERE status = :status AND dateResolved >= :since")
    fun countResolvedSince(status: ItemStatus, since: Date): Flow<Int>

    // Binned items that had a price, for the money-wasted total on Waste Stats.
    @Query("SELECT * FROM food_items WHERE status = 'BINNED' AND price IS NOT NULL AND dateResolved >= :since")
    fun getPricedBinnedSince(since: Date): Flow<List<FoodItem>>

    // Everything used or binned since the given date, for the monthly chart.
    @Query("SELECT * FROM food_items WHERE status != 'ACTIVE' AND dateResolved >= :since")
    fun getResolvedSince(since: Date): Flow<List<FoodItem>>

    // Foods binned most often, all time. Names are matched ignoring case and
    // spaces so "Milk" and "milk " count as one food.
    @Query(
        "SELECT name, COUNT(*) AS times FROM food_items WHERE status = 'BINNED' " +
            "GROUP BY LOWER(TRIM(name)) ORDER BY times DESC LIMIT :limit"
    )
    fun getMostBinned(limit: Int): Flow<List<BinnedFood>>

    // Same order as the full list, so searching doesn't reshuffle Home.
    @Query("SELECT * FROM food_items WHERE name LIKE '%' || :query || '%' ORDER BY expiryDate ASC")
    fun searchByName(query: String): Flow<List<FoodItem>>
}
