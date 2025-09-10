package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "user_interactions",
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
    ],
    indices = [Index(value = ["user_id", "product_id"], unique = true)]
)
data class UserInteraction(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "interaction_id")
    val interactionId: Int = 0,

    @ColumnInfo(name = "user_id", index = true)
    val userId: String,

    @ColumnInfo(name = "product_id", index = true)
    val productId: Int,

    @ColumnInfo(name = "interaction_type") // 'VIEW', 'CLICK', 'LIKE', 'PURCHASE', 'SHARE'
    val interactionType: String,

    @ColumnInfo(name = "interaction_weight") // 가중치 (VIEW: 1, CLICK: 2, LIKE: 3, PURCHASE: 5, SHARE: 4)
    val interactionWeight: Int,

    @ColumnInfo(name = "interaction_time")
    val interactionTime: Date,

    @ColumnInfo(name = "session_id")
    val sessionId: String? = null
)
