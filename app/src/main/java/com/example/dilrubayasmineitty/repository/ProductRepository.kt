package com.example.dilrubayasmineitty.repository

import com.example.dilrubayasmineitty.model.Product
import com.example.dilrubayasmineitty.network.ApiService
import com.example.dilrubayasmineitty.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException


class ProductRepository(private val apiService: ApiService) {

    suspend fun getProducts(): NetworkResult<List<Product>> {
        return handleApiCall { apiService.getProducts() }
    }

    suspend fun getProductDetails(id: Int): NetworkResult<Product> {
        return handleApiCall { apiService.getProductDetails(id) }
    }

    private suspend fun <T> handleApiCall(call: suspend () -> retrofit2.Response<T>): NetworkResult<T> {
        return withContext(Dispatchers.IO) {
            try {
                val response = call()
                if (response.isSuccessful) {
                    response.body()?.let {
                        NetworkResult.Success(it)
                    } ?: NetworkResult.Error("Empty response body")
                } else {
                    NetworkResult.Error("Server error: ${response.code()}")
                }
            } catch (e: UnknownHostException) {
                NetworkResult.NoInternet
            } catch (e: SocketTimeoutException) {
                NetworkResult.Error("Request timed out. Please try again.")
            } catch (e: IOException) {
                NetworkResult.Error("Network error. Please check your connection.")
            } catch (e: HttpException) {
                NetworkResult.Error("Server error. Please try again later.")
            } catch (e: Exception) {
                NetworkResult.Error("Something went wrong. Please try again.")
            }
        }
    }
}