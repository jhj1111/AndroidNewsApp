package com.example.andoridnewsapp.data.local.entry

import java.util.Date

data class UserPreference(
    val category1: String?,
    val category2: String?,
    val category3: String?,
    val category4: String?,
    val brand: String?,
    val maker: String?,
    val minPrice: Int?,
    val maxPrice: Int?,
    val priorityLevel: Int = 3, // 1(높음) ~ 5(낮음)
    val preferenceType: String = "LIKE", // 'LIKE', 'DISLIKE', 'NEUTRAL'
    val interactionCount: Int = 0, // 해당 선호도와 매칭된 상품 클릭/구매 횟수
    val successRate: Float = 0.0f,
    val createdAt: Date,
    val updatedAt: Date
)