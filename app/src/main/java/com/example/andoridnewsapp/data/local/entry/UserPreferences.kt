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
    val userId: String,

    @ColumnInfo(name = "category1")
    val category1: String?,

    @ColumnInfo(name = "category2")
    val category2: String?,

    @ColumnInfo(name = "category3")
    val category3: String?,

    @ColumnInfo(name = "category4")
    val category4: String?,

    @ColumnInfo(name = "brand")
    val brand: String?,

    @ColumnInfo(name = "maker")
    val maker: String?,

    @ColumnInfo(name = "min_price")
    val minPrice: Int?,

    @ColumnInfo(name = "max_price")
    val maxPrice: Int?,

    @ColumnInfo(name = "priority_level")
    val priorityLevel: Int = 3, // 1(높음) ~ 5(낮음)

    // 새로운 선호도 필드들
    @ColumnInfo(name = "preference_type") // 'LIKE', 'DISLIKE', 'NEUTRAL'
    val preferenceType: String = "LIKE",

    @ColumnInfo(name = "interaction_count") // 해당 선호도와 매칭된 상품 클릭/구매 횟수
    val interactionCount: Int = 0,

    @ColumnInfo(name = "success_rate") // 클릭률/구매율 (0.0 ~ 1.0)
    val successRate: Float = 0.0f,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Date
)

// 3. 상품 점수 계산 데이터 클래스
data class ProductScore(
    val product: Product,
    val score: Float,
    val reasons: List<String> // 추천 이유
)