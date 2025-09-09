package com.example.andoridnewsapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.andoridnewsapp.data.local.converter.DateConverter
import com.example.andoridnewsapp.data.local.dao.ProductDao
import com.example.andoridnewsapp.data.local.dao.ShoppingCacheDao
import com.example.andoridnewsapp.data.local.dao.UserDao
import com.example.andoridnewsapp.data.local.entry.Category
import com.example.andoridnewsapp.data.local.entry.PriceHistory
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.ProductAlert
import com.example.andoridnewsapp.data.local.entry.ProductCategory
import com.example.andoridnewsapp.data.local.entry.ProductType
import com.example.andoridnewsapp.data.local.entry.SearchHistory
import com.example.andoridnewsapp.data.local.entry.ShoppingCache
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.data.local.entry.UserPreferences
import com.example.andoridnewsapp.data.local.entry.Wishlist

@Database(
    entities = [
        User::class, SearchHistory::class, UserPreferences::class, Wishlist::class,
        Product::class, ShoppingCache::class, Category::class, PriceHistory::class, ProductAlert::class, ProductCategory::class, ProductType::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class ShoppingDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun userDao(): UserDao
    abstract fun shoppingCacheDao(): ShoppingCacheDao

    companion object {
        @Volatile
        private var INSTANCE: ShoppingDatabase? = null

        fun getInstance(context: Context): ShoppingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShoppingDatabase::class.java,
                    "shopping_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}