package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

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
    val userId: String,

    @ColumnInfo(name = "product_id", index = true)
    val productId: Int,

    @ColumnInfo(name = "target_price")
    val targetPrice: Int,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,

    @ColumnInfo(name = "triggered_at")
    val triggeredAt: Date?
)
