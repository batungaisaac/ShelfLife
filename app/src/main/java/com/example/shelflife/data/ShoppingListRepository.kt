package com.example.shelflife.data

import kotlinx.coroutines.flow.Flow

/** Wraps [ShoppingListDao] for the shopping list ViewModel. */
class ShoppingListRepository(private val shoppingListDao: ShoppingListDao) {

    val all: Flow<List<ShoppingListItem>> = shoppingListDao.getAll()

    suspend fun insert(item: ShoppingListItem): Long = shoppingListDao.insert(item)

    suspend fun update(item: ShoppingListItem) = shoppingListDao.update(item)

    /** True if an unticked entry with this name is already on the list. */
    suspend fun isOnList(name: String): Boolean = shoppingListDao.countUnchecked(name.trim()) > 0

    suspend fun delete(item: ShoppingListItem) = shoppingListDao.delete(item)

    suspend fun deleteChecked() = shoppingListDao.deleteChecked()
}
