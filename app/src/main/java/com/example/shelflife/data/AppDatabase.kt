package com.example.shelflife.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * The app's Room database, holding the food and shopping list tables.
 * There is only ever one instance; [getDatabase] creates it the first time.
 */
@Database(
    entities = [FoodItem::class, ShoppingListItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodItemDao(): FoodItemDao
    abstract fun shoppingListDao(): ShoppingListDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Returns the shared database. synchronized stops two threads building it at once. */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shelflife_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
