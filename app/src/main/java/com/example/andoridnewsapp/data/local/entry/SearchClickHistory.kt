package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "search_click_history",
    foreignKeys = [
        ForeignKey(
            entity = SearchHistory::class,
            parentColumns = ["search_id"],
            childColumns = ["search_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Product::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SearchClickHistory(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "click_id")
    val clickId: Int = 0,

    @ColumnInfo(name = "search_id", index = true)
    val searchId: Int,

    @ColumnInfo(name = "product_id", index = true)
    val productId: Int,

    @ColumnInfo(name = "clicked_at")
    val clickedAt: Date = Date()
)
