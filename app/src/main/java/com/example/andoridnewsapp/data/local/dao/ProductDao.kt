package com.example.andoridnewsapp.data.local.dao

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

    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(products: List<Product>)
    // Delete
    @Delete
    suspend fun delete(product: Product)

}