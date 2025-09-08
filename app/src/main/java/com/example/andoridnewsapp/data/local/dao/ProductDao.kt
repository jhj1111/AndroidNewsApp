package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.Product

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(products: List<Product>)

    @Query("SELECT * FROM product WHERE title LIKE '%' || :query || '%'")
    suspend fun searchProducts(query: String): List<Product>

}