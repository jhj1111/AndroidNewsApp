package com.example.andoridnewsapp.data.remote.api

import com.example.andoridnewsapp.data.local.entry.Product
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.Date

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