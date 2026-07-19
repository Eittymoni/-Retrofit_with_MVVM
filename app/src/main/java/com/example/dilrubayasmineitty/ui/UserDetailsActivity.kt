package com.example.dilrubayasmineitty.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.dilrubayasmineitty.R
import com.example.dilrubayasmineitty.databinding.ActivityUserDetailsBinding
import com.example.dilrubayasmineitty.model.User
import com.example.dilrubayasmineitty.utils.NetworkResult
import com.example.dilrubayasmineitty.viewmodel.UserDetailsViewModel
import kotlinx.coroutines.launch

class UserDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserDetailsBinding
    private val viewModel: UserDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUserDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val userId = intent.getIntExtra("USER_ID", -1)
        if (userId != -1) {
            viewModel.fetchUserDetails(userId)
        }

        observeViewModel()

        binding.btnRetry.setOnClickListener {
            if (userId != -1) {
                viewModel.fetchUserDetails(userId)
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.user.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.errorLayout.isVisible = false
                        }
                        is NetworkResult.Success -> {
                            binding.progressBar.isVisible = false
                            binding.errorLayout.isVisible = false
                            displayUserDetails(result.data)
                        }
                        is NetworkResult.Error -> {
                            binding.progressBar.isVisible = false
                            binding.errorLayout.isVisible = true
                            binding.tvError.text = result.message
                        }
                        is NetworkResult.NoInternet -> {
                            binding.progressBar.isVisible = false
                            binding.errorLayout.isVisible = true
                            binding.tvError.text = getString(R.string.error_no_internet)
                        }
                    }
                }
            }
        }
    }

    private fun displayUserDetails(user: User) {
        binding.tvName.text = user.name
        binding.tvUsername.text = getString(R.string.username_format, user.username)
        binding.tvEmail.text = user.email
        binding.tvPhone.text = user.phone
        binding.tvCompanyName.text = user.company.name

    }
}