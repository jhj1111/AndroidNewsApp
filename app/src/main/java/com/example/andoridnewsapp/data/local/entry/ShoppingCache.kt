package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 네이버 쇼핑 API 응답을 캐싱하기 위한 엔티티
 */
@Entity(
    tableName = "shopping_cache",
    indices = [Index(value = ["search_keyword", "category_filter"])]
)
data class ShoppingCache(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cache_id")
    val cacheId: Int = 0,

    @ColumnInfo(name = "search_keyword")    // "keyword_page_size" 형태
    val searchKeyword: String,

    @ColumnInfo(name = "api_response", typeAffinity = ColumnInfo.TEXT)
    val apiResponse: String, // API 응답을 JSON 문자열로 저장

    @ColumnInfo(name = "cached_at")
    val cachedAt: Date,

    @ColumnInfo(name = "expires_at")
    val expiresAt: Date,

    @ColumnInfo(name = "is_valid")
    val isValid: Boolean = true,

    @ColumnInfo(name = "category_filter")
    val categoryFilter: String? = null
)