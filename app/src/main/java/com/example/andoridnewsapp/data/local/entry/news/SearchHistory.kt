package com.example.andoridnewsapp.data.local.entry.news

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "search_history",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SearchHistory(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "search_id")
    val searchId: Int = 0,

    @ColumnInfo(name = "user_id")
    val userId: Int,

    @ColumnInfo(name = "search_keyword")
    val searchKeyword: String,

    @ColumnInfo(name = "searched_at")
    val searchedAt: Date,

    @ColumnInfo(name = "result_count")
    val resultCount: Int
)
