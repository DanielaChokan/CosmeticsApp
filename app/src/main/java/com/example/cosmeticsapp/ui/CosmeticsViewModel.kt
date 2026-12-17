package com.example.cosmeticsapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.cosmeticsapp.data.local.AppDatabase
import com.example.cosmeticsapp.data.local.CosmeticEntity
import com.example.cosmeticsapp.data.remote.RetrofitClient
import com.example.cosmeticsapp.data.repository.CosmeticsRepository
import com.example.cosmeticsapp.utils.CacheCheckAsyncTask
import kotlinx.coroutines.launch

class CosmeticsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CosmeticsRepository

    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _cacheStatus = MutableLiveData<String>()
    val cacheStatus: LiveData<String> = _cacheStatus

    val cosmeticsList: LiveData<List<CosmeticEntity>>

    init {
        val dao = AppDatabase.getDatabase(application).cosmeticDao()
        repository = CosmeticsRepository(dao, RetrofitClient.api)

        cosmeticsList = _searchQuery.switchMap { query ->
            if (query.isNullOrBlank()) {
                repository.allCosmetics
            } else {
                repository.searchCosmetics(query)
            }
        }
        refreshData()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refreshData() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.refreshCosmetics()
            _isLoading.value = false
            val size = cosmeticsList.value?.size ?: 0
            @Suppress("DEPRECATION")
            CacheCheckAsyncTask { status ->
                _cacheStatus.value = status
            }.execute(size)
        }
    }

    fun getCosmeticById(id: Int): LiveData<CosmeticEntity> = repository.getCosmeticById(id)

    fun toggleFavorite(item: CosmeticEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(item)
        }
    }
}