package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.SearchClickHistory
import com.example.andoridnewsapp.data.local.entry.UserPreference

@Dao
interface SearchClickHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(searchClickHistory: SearchClickHistory)

    @Query("""
        SELECT p.category1, p.category2, p.brand FROM search_click_history sch
        JOIN Product p ON sch.product_id = p.product_id
        JOIN search_history sh ON sch.search_id = sh.search_id
        WHERE sh.user_id = :userId
        GROUP BY p.category1, p.category2, p.brand
        ORDER BY COUNT(sch.product_id) DESC
        LIMIT 10
    """)
    suspend fun getTopUserPreferences(userId: String): List<UserPreference>
}
