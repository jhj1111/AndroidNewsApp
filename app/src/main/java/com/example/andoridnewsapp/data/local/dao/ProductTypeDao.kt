package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.andoridnewsapp.data.local.entry.ProductType

@Dao
interface ProductTypeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(productTypes: List<ProductType>)
}