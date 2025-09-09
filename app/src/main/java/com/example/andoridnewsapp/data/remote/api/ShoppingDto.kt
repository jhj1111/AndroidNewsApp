package com.example.andoridnewsapp.data.remote.api

import com.example.andoridnewsapp.data.local.entry.Product
import com.google.gson.annotations.SerializedName
import java.util.Date

// 최상위 응답 객체
data class ShoppingResponseDTO(
    @SerializedName("lastBuildDate")
    val lastBuildDate: String,
    @SerializedName("total")
    val total: Int,
    @SerializedName("start")
    val start: Int,
    @SerializedName("display")
    val display: Int,
    @SerializedName("items")
    val items: List<ItemDTO>
)

// 개별 상품 아이템 객체
data class ItemDTO(
    @SerializedName("title")
    val title: String,
    @SerializedName("link")
    val link: String,
    @SerializedName("image")
    val image: String,
    @SerializedName("lprice")
    val lprice: String,
    @SerializedName("hprice")
    val hprice: String,
    @SerializedName("mallName")
    val mallName: String,
    @SerializedName("productId")
    val productId: String,
    @SerializedName("productType")
    val productType: String,
    @SerializedName("brand")
    val brand: String,
    @SerializedName("maker")
    val maker: String,
    @SerializedName("category1")
    val category1: String,
    @SerializedName("category2")
    val category2: String,
    @SerializedName("category3")
    val category3: String,
    @SerializedName("category4")
    val category4: String
) {
    // API 응답(DTO)을 DB에 저장할 엔티티(Entity)로 변환하는 함수
    fun toEntity(): Product {
        return Product(
            title = title.replace("<b>", "").replace("</b>", ""),
//            naverLink = link,
//            imageUrl = image,
            link = link,
            image = image,
            lprice = lprice.toIntOrNull() ?: 0,
            hprice = hprice.toIntOrNull() ?: 0,
            mallName = mallName,
            naverProductId = productId,
            productType = productType.toIntOrNull() ?: 0,
            brand = brand,
            maker = maker,
            category1 = category1,
            category2 = category2,
            category3 = category3,
            category4 = category4,
            fullCategoryPath = "$category1 > $category2 > $category3 > $category4",
            createdAt = Date(),
            updatedAt = Date(),
            viewCount = 0,
            isDeleted = false
        )
    }
}
