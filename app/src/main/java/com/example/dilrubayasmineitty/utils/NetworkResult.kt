package com.example.dilrubayasmineitty.utils

sealed class NetworkResult<out T> {
    data object Loading : NetworkResult<Nothing>()
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String) : NetworkResult<Nothing>()
    data object NoInternet : NetworkResult<Nothing>()
}