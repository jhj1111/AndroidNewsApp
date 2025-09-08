package com.example.andoridnewsapp.data.local.entry.news

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "news")
data class News(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "news_id")
    val newsId: Int = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "original_link")
    val originalLink: String,

    @ColumnInfo(name = "naver_link")
    val naverLink: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "pub_date")
    val pubDate: Date,

    @ColumnInfo(name = "source")
    val source: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Date,

    @ColumnInfo(name = "view_count")
    val viewCount: Int,

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean
)
