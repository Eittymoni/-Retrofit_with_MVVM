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

class UserDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository(RetrofitClient.userApi)

    private val _user = MutableStateFlow<NetworkResult<User>>(NetworkResult.Loading)
    val user: StateFlow<NetworkResult<User>> = _user

    fun fetchUserDetails(id: Int) {
        viewModelScope.launch {
            _user.value = NetworkResult.Loading
            if (NetworkUtils.isInternetAvailable(getApplication())) {
                _user.value = repository.getUserDetails(id)
            } else {
                _user.value = NetworkResult.NoInternet
            }
        }
    }
}