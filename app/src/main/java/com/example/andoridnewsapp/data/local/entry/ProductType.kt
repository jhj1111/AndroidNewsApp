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
    indices = [Index(value = ["type_name"], unique = true)]
)
data class ProductType(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "type_id")
    val typeId: Int = 0,

    @ColumnInfo(name = "type_name")
    val typeName: String,

    @ColumnInfo(name = "type_description")
    val typeDescription: String?,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)