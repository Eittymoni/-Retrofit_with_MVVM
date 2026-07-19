package com.example.dilrubayasmineitty.ui

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.dilrubayasmineitty.R
import com.example.dilrubayasmineitty.adapter.ProductAdapter
import com.example.dilrubayasmineitty.databinding.FragmentHomeBinding
import com.example.dilrubayasmineitty.utils.NetworkResult
import com.example.dilrubayasmineitty.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductViewModel by viewModels()
    private lateinit var adapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        binding.btnRetry.setOnClickListener {
            viewModel.retry()
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter { product ->
            val intent = Intent(requireContext(), ProductDetailsActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            startActivity(intent)
        }
        binding.rvProducts.adapter = adapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.products.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.rvProducts.isVisible = false
                            binding.errorLayout.isVisible = false
                        }
                        is NetworkResult.Success -> {
                            binding.progressBar.isVisible = false
                            binding.rvProducts.isVisible = true
                            binding.errorLayout.isVisible = false
                            adapter.submitList(result.data)
                        }
                        is NetworkResult.Error -> {
                            binding.progressBar.isVisible = false
                            binding.rvProducts.isVisible = false
                            binding.errorLayout.isVisible = true
                            binding.tvError.text = result.message
                        }
                        is NetworkResult.NoInternet -> {
                            binding.progressBar.isVisible = false
                            binding.rvProducts.isVisible = false
                            binding.errorLayout.isVisible = true
                            binding.tvError.text = getString(R.string.error_no_internet)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}