package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 사용자가 설정한 상품 가격 알림 정보를 담는 엔티티
 */
@Entity(
    tableName = "product_alert",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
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
data class ProductAlert(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "alert_id")
    val alertId: Int = 0,

    @ColumnInfo(name = "user_id", index = true)
    val userId: Int,

    @ColumnInfo(name = "product_id", index = true)
    val productId: Int,

    @ColumnInfo(name = "target_price")
    val targetPrice: Int,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,

    @ColumnInfo(name = "triggered_at")
    val triggeredAt: Date? // 알림이 발생한 시간
)