package com.example.andoridnewsapp.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.Product

@Dao
interface ProductDao {
    @Query("SELECT * FROM product WHERE title LIKE '%' || :query || '%'")
    suspend fun searchProducts(query: String): List<Product>

    @Query("SELECT * FROM product WHERE product_id = :productId")
    suspend fun getProductById(productId: Int): Product?

    @Query("""
        SELECT p.* FROM product p
        INNER JOIN wishlist w ON p.product_id = w.product_id
        WHERE w.user_id = :userId AND p.title LIKE '%' || :query || '%'
    """)
    fun getWishlistPagingSource(userId: String, query: String): PagingSource<Int, Product>

    @Query("SELECT * FROM product WHERE brand IN (:brands) OR category1 IN (:categories) ORDER BY created_at DESC LIMIT 20")
    suspend fun getRecommendedProducts(brands: List<String>, categories: List<String>): List<Product>

    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(products: List<Product>)
    // Delete
    @Delete
    suspend fun delete(product: Product)

}