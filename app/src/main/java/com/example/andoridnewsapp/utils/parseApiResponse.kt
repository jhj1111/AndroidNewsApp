package com.example.andoridnewsapp.utils

import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.remote.api.ShoppingResponseDTO
//import com.example.andoridnewsapp.data.remote.api.ChannelDTO
import com.example.andoridnewsapp.data.repository.SearchResult
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun parseApiResponse(
    jsonResponse: String,
    searchKeyword: String = "",
    pageSize: Int = 10,
    currentPage: Int = 1
): SearchResult {
    try {
        // JSON 문자열을 API 응답 객체로 변환
//        val apiResponse = Gson().fromJson(jsonResponse, ChannelDTO::class.java)
        val apiResponse = Gson().fromJson(jsonResponse, ShoppingResponseDTO::class.java)

        val currentTime = Date()

        // API 응답의 items를 Product 엔티티로 변환
        val products = apiResponse.items.map { item ->
            Product(
                productId = 0, // auto-generated
                title = cleanHtmlTags(item.title), // HTML 태그 제거
                link = item.link,
                image = item.image,
                lprice = item.lprice.toIntOrNull() ?: 0,
                hprice = item.hprice.toIntOrNull() ?: 0,
                mallName = item.mallName,
                naverProductId = item.productId,
                productType = determineProductType(item.productType), // ProductType 매핑 필요
                brand = item.brand,
                maker = item.maker,
                category1 = item.category1,
                category2 = item.category2,
                category3 = item.category3,
                category4 = item.category4,
                fullCategoryPath = "$item.category1 > $item.category2 > $item.category3 > $item.category4",
                createdAt = currentTime,
                updatedAt = currentTime,
                viewCount = 0,
                isDeleted = false
            )
        }

        // SearchResult 객체 생성
        return SearchResult(
            totalCount = apiResponse.total,
            currentPage = currentPage,
            pageSize = pageSize,
            hasNext = (currentPage - 1) * pageSize + apiResponse.display < apiResponse.total,
            products = products,
            searchTitle = searchKeyword,
            lastUpdated = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(currentTime)
        )

    } catch (e: Exception) {
        // JSON 파싱 오류 시 빈 결과 반환
        return SearchResult(
            totalCount = 0,
            currentPage = currentPage,
            pageSize = pageSize,
            hasNext = false,
            products = emptyList(),
            searchTitle = searchKeyword,
            lastUpdated = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date())
        )
    }
}

private fun cleanHtmlTags(text: String): String {
    return text.replace(Regex("<[^>]*>"), "")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
}

// ProductType 매핑 함수 (ProductType 엔티티에 따라 구현 필요)
private fun determineProductType(productType: String?): Int {
    return when (productType) {
        "1" -> 1 // 가격비교 상품
        "2" -> 2 // 가격비교 비매칭 일반상품
        "3" -> 3 // 가격비교 매칭 일반상품
        "4" -> 4 // 가격비교 상품
        "5" -> 5 // 가격비교 비매칭 일반상품
        "6" -> 6 //	가격비교 매칭 일반상품
        "7" -> 7 //	가격비교 상품
        "8" -> 8 //	가격비교 비매칭 일반상품
        "9" -> 9 //	가격비교 매칭 일반상품
        "10" -> 10 // 가격비교 상품
        "11" -> 11 // 가격비교 비매칭 일반상품
        "12" -> 13 // 가격비교 매칭 일반상품
        else -> 1 // 기본값
    }
}