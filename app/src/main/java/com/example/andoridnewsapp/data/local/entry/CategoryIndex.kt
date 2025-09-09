package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 카테고리 정보를 인덱싱하여 저장하는 엔티티
 * 기존 Category, ProductCategory를 대체
 */
@Entity(
    tableName = "category_index",
    indices = [Index(value = ["category_name"], unique = true)]
)
data class CategoryIndex(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "category_index_id")
    val categoryIndexId: Int = 0,

    @ColumnInfo(name = "category_name")
    val categoryName: String,

    @ColumnInfo(name = "category_level")
    val categoryLevel: Int,

    @ColumnInfo(name = "product_count")
    val productCount: Int = 0,

    @ColumnInfo(name = "last_updated")
    val lastUpdated: Date,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)