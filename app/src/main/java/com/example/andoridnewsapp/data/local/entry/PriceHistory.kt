package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 상품의 가격 변동 이력을 담는 엔티티
 */
@Entity(
    tableName = "price_history",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["product_id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PriceHistory(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "price_history_id")
    val priceHistoryId: Int = 0,

    @ColumnInfo(name = "product_id", index = true)
    val productId: Int,

    @ColumnInfo(name = "lprice")
    val lprice: Int,

    @ColumnInfo(name = "hprice")
    val hprice: Int,

    @ColumnInfo(name = "recorded_at")
    val recordedAt: Date,

    @ColumnInfo(name = "source")
    val source: String? // 가격 정보 출처 (e.g., "Naver API", "Manual")
)