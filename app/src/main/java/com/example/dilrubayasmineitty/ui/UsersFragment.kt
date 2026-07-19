package com.example.dilrubayasmineitty.ui
import androidx.fragment.app.viewModels
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.dilrubayasmineitty.R
import com.example.dilrubayasmineitty.adapter.UserAdapter
import com.example.dilrubayasmineitty.databinding.FragmentUsersBinding
import com.example.dilrubayasmineitty.utils.NetworkResult
import com.example.dilrubayasmineitty.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class UsersFragment : Fragment() {

    private var _binding: FragmentUsersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserViewModel by viewModels()
    private lateinit var adapter: UserAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsersBinding.inflate(inflater, container, false)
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
        adapter = UserAdapter { user ->
            val intent = Intent(requireContext(), UserDetailsActivity::class.java)
            intent.putExtra("USER_ID", user.id)
            startActivity(intent)
        }
        binding.rvUsers.adapter = adapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch() {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.users.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.rvUsers.isVisible = false
                            binding.errorLayout.isVisible = false
                        }
                        is NetworkResult.Success -> {
                            binding.progressBar.isVisible = false
                            binding.rvUsers.isVisible = true
                            binding.errorLayout.isVisible = false
                            adapter.submitList(result.data)
                        }
                        is NetworkResult.Error -> {
                            binding.progressBar.isVisible = false
                            binding.rvUsers.isVisible = false
                            binding.errorLayout.isVisible = true
                            binding.tvError.text = result.message
                        }
                        is NetworkResult.NoInternet -> {
                            binding.progressBar.isVisible = false
                            binding.rvUsers.isVisible = false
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