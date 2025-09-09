package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 사용자별 검색 기록을 담는 엔티티
 */
@Entity(
    tableName = "search_history",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["search_keyword"])]
)
data class SearchHistory(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "search_id")
    val searchId: Int = 0,

    @ColumnInfo(name = "user_id", index = true)
    val userId: String,

    @ColumnInfo(name = "search_keyword")
    val searchKeyword: String,

    @ColumnInfo(name = "searched_at")
    val searchedAt: Date,

    @ColumnInfo(name = "result_count")
    val resultCount: Int,

    @ColumnInfo(name = "search_filters")
    val searchFilters: String?, // JSON 형태의 문자열로 필터 정보 저장

    @ColumnInfo(name = "category_filter")
    val categoryFilter: String?
)