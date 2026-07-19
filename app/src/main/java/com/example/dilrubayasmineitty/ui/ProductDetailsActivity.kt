package com.example.dilrubayasmineitty.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.example.dilrubayasmineitty.R

import com.example.dilrubayasmineitty.databinding.ActivityProductDetailsBinding
import com.example.dilrubayasmineitty.model.Product
import com.example.dilrubayasmineitty.utils.NetworkResult
import com.example.dilrubayasmineitty.viewmodel.ProductDetailsViewModel
import kotlinx.coroutines.launch


class ProductDetailsActivity : AppCompatActivity() {

private lateinit var binding: ActivityProductDetailsBinding
    private val viewModel: ProductDetailsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
binding = ActivityProductDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)



        val productId = intent.getIntExtra("PRODUCT_ID", -1)
        if (productId != -1) {
            viewModel.fetchProductDetails(productId)
        }

        observeViewModel()

        binding.btnRetry.setOnClickListener {
            if (productId != -1) {
                viewModel.fetchProductDetails(productId)
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.product.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.errorLayout.isVisible = false
                        }

                        is NetworkResult.Success -> {
                            binding.progressBar.isVisible = false
                            binding.errorLayout.isVisible = false
                            displayProductDetails(result.data)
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

    private fun displayProductDetails(product: Product) {
        binding.tvTitle.text = product.title
        binding.tvCategory.text = product.category
        binding.tvPrice.text = getString(R.string.price_format, product.price)
        binding.tvRating.text = getString(R.string.rating_format, product.rating.rate, product.rating.count)
        binding.tvDescription.text = product.description

        Glide.with(this)
            .load(product.image)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(binding.ivProduct)

    }
}