package com.example.andoridnewsapp.data.local.entry.news

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "news_cache")
data class NewsCache(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cache_id")
    val cacheId: Int = 0,

    @ColumnInfo(name = "search_keyword")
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
