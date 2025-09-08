package com.example.andoridnewsapp.data.local.entry.news

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "bookmark",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = News::class,
            parentColumns = ["news_id"],
            childColumns = ["news_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Bookmark(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "bookmark_id")
    val bookmarkId: Int = 0,

    @ColumnInfo(name = "user_id")
    val userId: Int,

    @ColumnInfo(name = "news_id")
    val newsId: Int,

    @ColumnInfo(name = "bookmarked_at")
    val bookmarkedAt: Date,

    @ColumnInfo(name = "memo")
    val memo: String?,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean
)
