package com.example.cosmeticsapp.ui.list

import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.SearchView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.cosmeticsapp.R
import com.example.cosmeticsapp.databinding.FragmentCatalogBinding
import com.example.cosmeticsapp.ui.CosmeticsViewModel

class CatalogFragment : Fragment(R.layout.fragment_catalog) {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CosmeticsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCatalogBinding.bind(view)

        val adapter = CosmeticsAdapter(
            onItemClick = { cosmetic ->
                val bundle = bundleOf("cosmeticId" to cosmetic.id)
                findNavController().navigate(R.id.action_catalog_to_detail, bundle)
            },
            onFavoriteClick = { cosmetic ->
                viewModel.toggleFavorite(cosmetic)
            }
        )

        binding.rvCosmetics.adapter = adapter

        viewModel.cosmeticsList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.swipeRefresh.isRefreshing = loading
        }

        viewModel.cacheStatus.observe(viewLifecycleOwner) { status ->
            binding.tvCacheStatus.text = status
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshData()
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText.orEmpty())
                return true
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}