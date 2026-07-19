package com.example.dilrubayasmineitty.network

import com.example.dilrubayasmineitty.model.Product
import com.example.dilrubayasmineitty.model.User
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("products")
    suspend fun getProducts(): Response<List<Product>>

    @GET("products/{id}")
    suspend fun getProductDetails(@Path("id") id: Int): Response<Product>

    @GET("users")
    suspend fun getUsers(): Response<List<User>>

    @GET("users/{id}")
    suspend fun getUserDetails(@Path("id") id: Int): Response<User>
}