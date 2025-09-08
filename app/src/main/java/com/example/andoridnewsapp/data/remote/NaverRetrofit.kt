package com.example.andoridnewsapp.data.remote

import com.example.andoridnewsapp.data.remote.api.ShoppingApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NaverRetrofit {
    private val retrofit by lazy {
            Retrofit.Builder()
                .baseUrl("https://openapi.naver.com/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

    val api: ShoppingApi by lazy {
        retrofit.create(ShoppingApi::class.java)
    }
}