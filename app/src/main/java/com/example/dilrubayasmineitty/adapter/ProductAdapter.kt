package com.example.dilrubayasmineitty.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.dilrubayasmineitty.R
import com.example.dilrubayasmineitty.databinding.RowProductBinding
import com.example.dilrubayasmineitty.model.Product


class ProductAdapter(private val onItemClick: (Product) -> Unit) :
    ListAdapter<Product,ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = RowProductBinding.inflate(LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(private val binding: RowProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            val context = binding.root.context
            binding.tvTitle.text = product.title
            binding.tvCategory.text = product.category
            binding.tvPrice.text = context.getString(R.string.price_format, product.price)

            // If tvRating exists in the layout (it does in the current one)
            binding.tvRating.text = context.getString(R.string.rating_short_format, product.rating.rate, product.rating.count)

            Glide.with(context)
                .load(product.image)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.ivProduct)

            binding.root.setOnClickListener {
                onItemClick(product)
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}