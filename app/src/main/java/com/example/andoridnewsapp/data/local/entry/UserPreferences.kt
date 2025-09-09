package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 사용자별 선호 설정 정보를 담는 엔티티
 */
@Entity(
    tableName = "user_preferences",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserPreferences(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "preference_id")
    val preferenceId: Int = 0,

    @ColumnInfo(name = "user_id", index = true)
    val userId: Int,

    // ERD에 따라 카테고리 ID 대신 문자열로 저장
    @ColumnInfo(name = "category1")
    val category1: String?,

    @ColumnInfo(name = "category2")
    val category2: String?,

    @ColumnInfo(name = "category3")
    val category3: String?,

    @ColumnInfo(name = "category4")
    val category4: String?,

    @ColumnInfo(name = "min_price")
    val minPrice: Int?,

    @ColumnInfo(name = "max_price")
    val maxPrice: Int?,

    @ColumnInfo(name = "priority_level")
    val priorityLevel: Int = 3,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Date
)