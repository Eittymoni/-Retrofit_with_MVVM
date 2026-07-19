package com.example.dilrubayasmineitty.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dilrubayasmineitty.model.User
import com.example.dilrubayasmineitty.network.RetrofitClient
import com.example.dilrubayasmineitty.repository.UserRepository
import com.example.dilrubayasmineitty.utils.NetworkResult
import com.example.dilrubayasmineitty.utils.NetworkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository(RetrofitClient.userApi)

    private val _users = MutableStateFlow<NetworkResult<List<User>>>(NetworkResult.Loading)
    val users: StateFlow<NetworkResult<List<User>>> = _users

    init {
        fetchUsers()
    }

    fun fetchUsers() {
        viewModelScope.launch {
            _users.value = NetworkResult.Loading
            if (NetworkUtils.isInternetAvailable(getApplication())) {
                _users.value = repository.getUsers()
            } else {
                _users.value = NetworkResult.NoInternet
            }
        }
    }

    fun retry() {
        fetchUsers()
    }
}