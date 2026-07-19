package com.example.dilrubayasmineitty.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dilrubayasmineitty.model.Product
import com.example.dilrubayasmineitty.network.RetrofitClient
import com.example.dilrubayasmineitty.repository.ProductRepository
import com.example.dilrubayasmineitty.utils.NetworkResult
import com.example.dilrubayasmineitty.utils.NetworkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(RetrofitClient.productApi)

    private val _products = MutableStateFlow<NetworkResult<List<Product>>>(NetworkResult.Loading)
    val products: StateFlow<NetworkResult<List<Product>>> = _products

    init {
        fetchProducts()
    }

    fun fetchProducts() {
        viewModelScope.launch {
            _products.value = NetworkResult.Loading
            if (NetworkUtils.isInternetAvailable(getApplication())) {
                _products.value = repository.getProducts()
            } else {
                _products.value = NetworkResult.NoInternet
            }
        }
    }

    fun retry() {
        fetchProducts()
    }
}