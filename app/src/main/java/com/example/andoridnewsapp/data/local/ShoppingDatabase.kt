package com.example.andoridnewsapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.andoridnewsapp.data.local.converter.DateConverter
import com.example.andoridnewsapp.data.local.dao.ProductDao
import com.example.andoridnewsapp.data.local.dao.ProductTypeDao
import com.example.andoridnewsapp.data.local.dao.SearchClickHistoryDao
import com.example.andoridnewsapp.data.local.dao.SearchHistoryDao
import com.example.andoridnewsapp.data.local.dao.ShoppingCacheDao
import com.example.andoridnewsapp.data.local.dao.UserDao
import com.example.andoridnewsapp.data.local.dao.WishlistDao
import com.example.andoridnewsapp.data.local.entry.CategoryIndex
import com.example.andoridnewsapp.data.local.entry.PriceHistory
import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.ProductAlert
import com.example.andoridnewsapp.data.local.entry.ProductType
import com.example.andoridnewsapp.data.local.entry.SearchClickHistory
import com.example.andoridnewsapp.data.local.entry.SearchHistory
import com.example.andoridnewsapp.data.local.entry.ShoppingCache
import com.example.andoridnewsapp.data.local.entry.User
import com.example.andoridnewsapp.data.local.entry.UserPreferences
import com.example.andoridnewsapp.data.local.dao.UserInteractionDao
import com.example.andoridnewsapp.data.local.entry.UserInteraction
import com.example.andoridnewsapp.data.local.entry.Wishlist
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Product::class,
        Wishlist::class,
        CategoryIndex::class,
        SearchHistory::class,
        UserPreferences::class,
        PriceHistory::class,
        ProductAlert::class,
        ShoppingCache::class,
        ProductType::class,
        SearchClickHistory::class,
        UserInteraction::class
    ],
    version = 1, // Incremented version
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class ShoppingDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun userDao(): UserDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun shoppingCacheDao(): ShoppingCacheDao
    abstract fun productTypeDao(): ProductTypeDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun searchClickHistoryDao(): SearchClickHistoryDao
    abstract fun userInteractionDao(): UserInteractionDao

    companion object {
        @Volatile
        private var INSTANCE: ShoppingDatabase? = null

        fun getInstance(context: Context): ShoppingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShoppingDatabase::class.java,
                    "shopping_database"
                )
                    .addCallback(ShoppingDatabaseCallback(CoroutineScope(SupervisorJob())))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class ShoppingDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateProductTypes(database.productTypeDao())
                    }
                }
            }

            suspend fun populateProductTypes(productTypeDao: ProductTypeDao) {
                val productTypes = listOf(
                    ProductType(1, "일반상품", "가격비교 상품", "일반적인 가격비교 상품", true),
                    ProductType(2, "일반상품", "가격비교 비매칭 일반상품", "가격비교에 매칭되지 않은 일반상품", true),
                    ProductType(3, "일반상품", "가격비교 매칭 일반상품", "가격비교에 매칭된 일반상품", true),
                    ProductType(4, "중고상품", "가격비교 상품", "중고 가격비교 상품", true),
                    ProductType(5, "중고상품", "가격비교 비매칭 일반상품", "가격비교에 매칭되지 않은 중고상품", true),
                    ProductType(6, "중고상품", "가격비교 매칭 일반상품", "가격비교에 매칭된 중고상품", true),
                    ProductType(7, "단종상품", "가격비교 상품", "단종된 가격비교 상품", true),
                    ProductType(8, "단종상품", "가격비교 비매칭 일반상품", "가격비교에 매칭되지 않은 단종상품", true),
                    ProductType(9, "단종상품", "가격비교 매칭 일반상품", "가격비교에 매칭된 단종상품", true),
                    ProductType(10, "판매예정상품", "가격비교 상품", "판매 예정인 가격비교 상품", true),
                    ProductType(11, "판매예정상품", "가격비교 비매칭 일반상품", "가격비교에 매칭되지 않은 판매예정상품", true),
                    ProductType(12, "판매예정상품", "가격비교 매칭 일반상품", "가격비교에 매칭된 판매예정상품", true)
                )
                productTypeDao.insertAll(productTypes)
            }
        }
    }
}

data class productWithDetails(
    @Embedded
    val product: Product,

    @Relation(
        parentColumn = "product_type",
        entityColumn = "type_id"
    )
    val productType: ProductType,
)
