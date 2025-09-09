package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 사용자별 위시리스트 정보를 담는 엔티티
 */
@Entity(
    tableName = "wishlist",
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
data class Wishlist(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "wishlist_id")
    val wishlistId: Int = 0,

    @ColumnInfo(name = "user_id", index = true)
    val userId: String,

    @ColumnInfo(name = "product_id", index = true)
    val productId: Int,

    @ColumnInfo(name = "added_at")
    val addedAt: Date = Date(),

    @ColumnInfo(name = "memo")
    val memo: String?,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "priority_level")
    val priorityLevel: Int = 3 // 기본 우선순위
)