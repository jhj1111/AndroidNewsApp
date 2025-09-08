package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "shopping_cache",
    indices = [Index(value = ["search_keyword"])]
)
data class ShoppingCache(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cache_id")
    val cacheId: Int = 0,

    @ColumnInfo(name = "search_keyword")    // "keyword_page_size" 형태
    val searchKeyword: String,

    @ColumnInfo(name = "api_response")
    val apiResponse: String,

    @ColumnInfo(name = "cached_at")
    val cachedAt: Date,

    @ColumnInfo(name = "expires_at")
    val expiresAt: Date,

    @ColumnInfo(name = "is_valid")
    val isValid: Boolean
)
