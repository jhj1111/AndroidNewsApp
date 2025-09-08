package com.example.andoridnewsapp.data.local.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "product",
    foreignKeys = [
        ForeignKey(
            entity = ProductType::class,
            parentColumns = ["type_id"],
            childColumns = ["product_type"]
        )
    ],
    indices = [
        Index(value = ["naver_product_id"], unique = true),
        Index(value = ["title"]),
        Index(value = ["brand", "maker"])
    ]
)
data class Product(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "product_id")
    val productId: Int = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "naver_link",)
    val link: String,

    @ColumnInfo(name = "image_url")
    val image: String?,

    @ColumnInfo(name = "lprice")
    val lprice: Int,

    @ColumnInfo(name = "hprice")
    val hprice: Int,

    @ColumnInfo(name = "mall_name")
    val mallName: String,

    @ColumnInfo(name = "naver_product_id")
    val naverProductId: String,

    @ColumnInfo(name = "product_type", index = true)
    val productType: Int,

    @ColumnInfo(name = "brand")
    val brand: String?,

    @ColumnInfo(name = "maker")
    val maker: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Date,

    @ColumnInfo(name = "view_count")
    val viewCount: Int,

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean
)
