package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.SearchHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(searchHistory: SearchHistory): Long

    // 동일한 키워드는 가장 최근 검색 기록만 가져오도록 수정
    @Query("""
        SELECT * FROM search_history
        WHERE search_id IN (
            SELECT MAX(search_id) FROM search_history WHERE user_id = :userId GROUP BY search_keyword
        )
        ORDER BY searched_at DESC LIMIT 15
    """)
    fun getRecentSearches(userId: String): Flow<List<SearchHistory>>

    @Delete
    suspend fun delete(searchHistory: SearchHistory)

    @Query("DELETE FROM search_history WHERE user_id = :userId")
    suspend fun clearAll(userId: String)

    @Query("""
        SELECT DISTINCT search_keyword FROM search_history
        WHERE search_keyword LIKE '%' || :query || '%' AND search_keyword != :query
        ORDER BY searched_at DESC
        LIMIT 5
    """)
    fun getRelatedKeywords(query: String): kotlinx.coroutines.flow.Flow<List<String>>
}