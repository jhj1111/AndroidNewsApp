package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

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
    val isActive: Boolean
)
