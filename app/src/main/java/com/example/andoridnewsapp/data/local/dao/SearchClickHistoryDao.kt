package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.SearchClickHistory

data class InferredPreference(
    val category1: String?,
    val category2: String?,
    val category3: String?,
    val category4: String?,
    val brand: String?,
    val maker: String?,
    val interactionCount: Int
)

@Dao
interface SearchClickHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(searchClickHistory: SearchClickHistory)

    @Query("""
        SELECT p.category1, p.category2, p.category3, p.category4, p.brand, p.maker, COUNT(sch.click_id) as interactionCount
        FROM search_click_history sch
        JOIN Product p ON sch.product_id = p.product_id
        JOIN search_history sh ON sch.search_id = sh.search_id
        WHERE sh.user_id = :userId
        GROUP BY p.category1, p.category2, p.category3, p.category4, p.brand, p.maker
        ORDER BY interactionCount DESC
        LIMIT 10
    """)
    suspend fun getInferredPreferences(userId: String): List<InferredPreference>
}
