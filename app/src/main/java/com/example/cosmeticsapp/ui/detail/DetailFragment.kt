package com.example.cosmeticsapp.ui.detail

import android.os.Bundle
import android.view.View
import androidx.compose.material3.MaterialTheme
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.example.cosmeticsapp.R
import com.example.cosmeticsapp.databinding.FragmentDetailBinding
import com.example.cosmeticsapp.ui.CosmeticsViewModel
import com.example.cosmeticsapp.ui.compose.CosmeticInteractiveCard

class DetailFragment : Fragment(R.layout.fragment_detail) {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CosmeticsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetailBinding.bind(view)

        val cosmeticId = arguments?.getInt("cosmeticId") ?: 1

        viewModel.getCosmeticById(cosmeticId).observe(viewLifecycleOwner) { item ->
            item ?: return@observe
            binding.tvDetailBrand.text = item.brand
            binding.tvDetailName.text = item.name
            binding.tvDetailCategory.text = "Категорія: ${item.category}"
            binding.tvDetailPrice.text = String.format("Ціна: $%.2f", item.price)
            binding.tvDetailDescription.text = item.description

            Glide.with(this)
                .load(item.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.ivDetailImage)

            binding.composeDetailSection.setContent {
                MaterialTheme {
                    CosmeticInteractiveCard(
                        isFavorite = item.isFavorite,
                        onToggleFavorite = { viewModel.toggleFavorite(item) }
                    )
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}