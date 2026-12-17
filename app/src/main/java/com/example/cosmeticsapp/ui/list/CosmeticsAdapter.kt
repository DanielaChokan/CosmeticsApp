package com.example.cosmeticsapp.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cosmeticsapp.data.local.CosmeticEntity
import com.example.cosmeticsapp.databinding.ItemCosmeticBinding

class CosmeticsAdapter(
    private val onItemClick: (CosmeticEntity) -> Unit,
    private val onFavoriteClick: (CosmeticEntity) -> Unit
) : ListAdapter<CosmeticEntity, CosmeticsAdapter.CosmeticViewHolder>(DiffCallback) {

    class CosmeticViewHolder(val binding: ItemCosmeticBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CosmeticViewHolder {
        val binding = ItemCosmeticBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CosmeticViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CosmeticViewHolder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvBrand.text = item.brand
            tvName.text = item.name
            tvPrice.text = String.format("$%.2f • %s", item.price, item.category)

            val starRes = if (item.isFavorite) {
                android.R.drawable.btn_star_big_on
            } else {
                android.R.drawable.btn_star_big_off
            }
            btnFavorite.setImageResource(starRes)

            Glide.with(ivProduct.context)
                .load(item.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(ivProduct)

            root.setOnClickListener { onItemClick(item) }
            btnFavorite.setOnClickListener { onFavoriteClick(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<CosmeticEntity>() {
        override fun areItemsTheSame(oldItem: CosmeticEntity, newItem: CosmeticEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CosmeticEntity, newItem: CosmeticEntity) = oldItem == newItem
    }
}