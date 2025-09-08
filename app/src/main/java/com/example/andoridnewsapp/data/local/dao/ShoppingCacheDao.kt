package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.ShoppingCache

@Dao
interface ShoppingCacheDao {
    // 키워드로 캐시를 찾는 쿼리
    @Query(
        """SELECT * FROM shopping_cache 
            WHERE search_keyword = :keyword AND expires_at > :currentTime AND is_valid = 1
            """
    )
    suspend fun findByKeyword(keyword: String, currentTime: Long): ShoppingCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: ShoppingCache)

    @Query("DELETE FROM shopping_cache WHERE expires_at < :currentTime")
    suspend fun deleteExpiredCashes(currentTime: Long)

    @Query("UPDATE shopping_cache SET is_valid = 0 WHERE cache_id = :cacheId")
    suspend fun invalidateCache(cacheId: Int)

    @Query("UPDATE shopping_cache SET is_valid = 0 WHERE search_keyword LIKE '%' || :keyword || '%'")
    suspend fun invalidateAllCachesByKeyword(keyword: String)

    @Query("UPDATE shopping_cache SET is_valid = 1 WHERE cache_id = :cacheId")
    suspend fun validateCache(cacheId: Int)

    @Query("DELETE FROM shopping_cache")
    suspend fun clearAllCache()
}