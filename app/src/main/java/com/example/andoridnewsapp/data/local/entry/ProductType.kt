package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 상품의 타입을 정의하는 엔티티 (e.g., "일반상품", "중고상품")
 */
@Entity(
    tableName = "product_type",
    indices = [Index(value = ["main_category", "sub_category"], unique = true)]
)
data class ProductType(
    @PrimaryKey
    @ColumnInfo(name = "type_id")
    val typeId: Int,

    @ColumnInfo(name = "main_category")
    val mainCategory: String,

    @ColumnInfo(name = "sub_category")
    val subCategory: String,

    @ColumnInfo(name = "type_description")
    val typeDescription: String?,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)