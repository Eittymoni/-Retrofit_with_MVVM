package com.example.dilrubayasmineitty.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val PRODUCT_BASE_URL = "https://fakestoreapi.com/"
    private const val USER_BASE_URL = "https://jsonplaceholder.typicode.com/"

    val productApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(PRODUCT_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val userApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(USER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}