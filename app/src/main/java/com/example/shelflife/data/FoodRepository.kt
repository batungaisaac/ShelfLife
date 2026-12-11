package com.example.shelflife.data

import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * The one place the ViewModels go for food items. It hides the DAO so the UI
 * doesn't depend on Room directly.
 */
class FoodRepository(private val foodItemDao: FoodItemDao) {

    /** Every item, including used and binned ones. */
    val all: Flow<List<FoodItem>> = foodItemDao.getAll()

    val allActive: Flow<List<FoodItem>> = foodItemDao.getAllActive()

    fun expiringWithin(days: Int): Flow<List<FoodItem>> = foodItemDao.getExpiringWithin(days)

    fun byStatus(status: ItemStatus): Flow<List<FoodItem>> = foodItemDao.getByStatus(status)

    fun countResolvedSince(status: ItemStatus, since: Date): Flow<Int> =
        foodItemDao.countResolvedSince(status, since)

    fun resolvedSince(since: Date): Flow<List<FoodItem>> = foodItemDao.getResolvedSince(since)

    fun mostBinned(limit: Int): Flow<List<BinnedFood>> = foodItemDao.getMostBinned(limit)

    fun pricedBinnedSince(since: Date): Flow<List<FoodItem>> = foodItemDao.getPricedBinnedSince(since)

    /** Items whose name contains [query]. */
    fun search(query: String): Flow<List<FoodItem>> = foodItemDao.searchByName(query)

    suspend fun getById(id: Long): FoodItem? = foodItemDao.getById(id)

    suspend fun insert(item: FoodItem): Long = foodItemDao.insert(item)

    suspend fun update(item: FoodItem) = foodItemDao.update(item)

    suspend fun delete(item: FoodItem) = foodItemDao.delete(item)
}
