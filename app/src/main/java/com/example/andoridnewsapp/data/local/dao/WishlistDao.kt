package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.ProductType
import com.example.andoridnewsapp.data.local.entry.Wishlist

@Dao
interface WishlistDao {
    // SELECT
    @Query("SELECT * FROM wishlist")
    suspend fun getAllWishlists(): List<Wishlist>
    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wishlist: Wishlist): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(productTypes: List<Wishlist>)
    // DELETE
    @Delete
    suspend fun delete(wishlist: Wishlist)
}