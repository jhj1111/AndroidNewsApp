package com.example.andoridnewsapp.data.local.entry.news

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "news_category",
    foreignKeys = [
        ForeignKey(
            entity = News::class,
            parentColumns = ["news_id"],
            childColumns = ["news_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["category_id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class NewsCategory(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "news_category_id")
    val newsCategoryId: Int = 0,

    @ColumnInfo(name = "news_id")
    val newsId: Int,

    @ColumnInfo(name = "category_id")
    val categoryId: Int,

    @ColumnInfo(name = "assigned_at")
    val assignedAt: Date
)
