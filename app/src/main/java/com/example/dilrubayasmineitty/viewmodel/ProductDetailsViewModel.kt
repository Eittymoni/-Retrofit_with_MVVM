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

class ProductDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(RetrofitClient.productApi)

    private val _product = MutableStateFlow<NetworkResult<Product>>(NetworkResult.Loading)
    val product: StateFlow<NetworkResult<Product>> = _product

    fun fetchProductDetails(id: Int) {
        viewModelScope.launch {
            _product.value = NetworkResult.Loading
            if (NetworkUtils.isInternetAvailable(getApplication())) {
                _product.value = repository.getProductDetails(id)
            } else {
                _product.value = NetworkResult.NoInternet
            }
        }
    }
}