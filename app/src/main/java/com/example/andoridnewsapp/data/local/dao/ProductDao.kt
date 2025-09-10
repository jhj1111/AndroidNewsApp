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

    @Query("""
        SELECT p.* FROM Product p
        JOIN search_click_history sch ON p.product_id = sch.product_id
        JOIN search_history sh ON sch.search_id = sh.search_id
        WHERE sh.search_keyword = :query
        GROUP BY p.product_id
        ORDER BY COUNT(sch.click_id) DESC
        LIMIT 10
    """)
    suspend fun getMostClickedProductsForQuery(query: String): List<Product>

    @Query("SELECT * FROM product ORDER BY created_at DESC LIMIT :limit")
    suspend fun getNewArrivals(limit: Int): List<Product>

    @Query("""
        SELECT p.* FROM product p
        INNER JOIN wishlist w ON p.product_id = w.product_id
        WHERE w.user_id = :userId
        ORDER BY w.added_at DESC
        LIMIT :limit
    """)
    suspend fun getWishlistProducts(userId: String, limit: Int): List<Product>

    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(products: List<Product>)
    // Delete
    @Delete
    suspend fun delete(product: Product)

}