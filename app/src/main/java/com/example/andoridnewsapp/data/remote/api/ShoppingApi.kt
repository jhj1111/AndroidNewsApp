package com.example.andoridnewsapp.data.remote.api

import com.example.andoridnewsapp.data.local.entry.Product
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.Date

// 전체 RSS 응답 구조
//data class ShoppingResponseDTO(
//    val rss: RssDTO
//)
//
//data class RssDTO(
//    val version: String,
//    val channel: ChannelDTO
//)
//
//data class ChannelDTO(
//    // 메타 정보
//    val title: String,
//    val link: String,
//    val description: String,
//    val lastBuildDate: String,
//    val total: Int,
//    val start: Int,
//    val display: Int,
//
//    // 실제 상품 목록
//    val item: List<ShoppingDto>  // 또는 items (API 스펙에 따라)
//)
//
//data class ShoppingDto(
//    val title: String,
//    val link: String,
//    val image: String,
//    val lprice: String,
//    val hprice: String,
//    val mallName: String,
//    val productId: String,
//    val productType: String,
//    val brand: String,
//    val maker: String,
//    val category1: String,
//    val category2: String,
//    val category3: String,
//    val category4: String,
//    val category5: String,
//) {
//    fun toEntity(): Product =
//        Product(
//            productId = 0, // auto-generated
//            title = this.title,
//            link = this.link,
//            image = this.image,
//            lprice = this.lprice.toIntOrNull() ?: 0,
//            hprice = this.hprice.toIntOrNull() ?: 0,
//            mallName = this.mallName,
//            naverProductId = this.productId,
//            productType = this.productType.toIntOrNull() ?: 1,
//            brand = this.brand,
//            maker = this.maker,
//            createdAt = Date(),
//            updatedAt = Date(),
//            viewCount = 0,
//            isDeleted = false,
//        )
//}

interface ShoppingApi {
    @GET("search/shop.json")
    suspend fun getArticles(
//        @Header("4N2f4cbfAPyksQtpXunm") apiKey: String,
        @Header("X-Naver-Client-Id") clientId: String,   // X-Naver-Client-Id
        @Header("X-Naver-Client-Secret") clientSecret: String,     // tWkcbkE4mY
        @Query("query") query: String,
        @Query("display") display: Int = 10,
        @Query("start") start: Int = 1,
        @Query("sort") sort: String = "sim", // sim: 유사도순, date: 날짜순, asc: 오름차순, desc: 내림차순
        @Query("filter") filter: String? = null, // 설정 안함: 모든 상품(기본값), naverpay: 네이버페이 연동 상품
        /*
        검색 결과에서 제외할 상품 유형. exclude={option}:{option}:{option} 형태로 설정합니다(예: exclude=used:cbshop).
        - used: 중고
        - rental: 렌탈
        - cbshop: 해외직구, 구매대행
        */
        @Query("exclude") exclude: String? = null,
    ): ShoppingResponseDTO
}