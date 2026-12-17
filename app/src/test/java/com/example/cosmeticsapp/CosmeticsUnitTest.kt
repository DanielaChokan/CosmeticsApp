package com.example.cosmeticsapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.cosmeticsapp.data.local.CosmeticDao
import com.example.cosmeticsapp.data.local.CosmeticEntity
import com.example.cosmeticsapp.data.remote.CosmeticDto
import com.example.cosmeticsapp.data.remote.CosmeticsApiService
import com.example.cosmeticsapp.data.repository.CosmeticsRepository
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Rule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CosmeticsUnitTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private class FakeCosmeticDao : CosmeticDao {
        val items = mutableListOf<CosmeticEntity>()
        private val liveData = MutableLiveData<List<CosmeticEntity>>(emptyList())

        override fun getAllCosmetics(): LiveData<List<CosmeticEntity>> = liveData

        override fun searchCosmetics(query: String): LiveData<List<CosmeticEntity>> {
            return MutableLiveData(items.filter {
                it.name.contains(query, ignoreCase = true) || it.brand.contains(
                    query,
                    ignoreCase = true
                )
            })
        }

        override fun getCosmeticById(itemId: Int): LiveData<CosmeticEntity> {
            return MutableLiveData(items.first { it.id == itemId })
        }

        override suspend fun insertAll(newItems: List<CosmeticEntity>) {
            items.clear()
            items.addAll(newItems)
            liveData.postValue(items.toList())
        }

        override suspend fun updateCosmetic(item: CosmeticEntity) {
            val idx = items.indexOfFirst { it.id == item.id }
            if (idx != -1) items[idx] = item
        }

        override suspend fun clearAll() {
            items.clear()
        }
    }

    private class FakeApiService : CosmeticsApiService {
        override suspend fun getProducts(brand: String): List<CosmeticDto> = listOf(
            CosmeticDto(
                101,
                "maybelline",
                "Fit Me Matte",
                "foundation",
                "12.50",
                "Матуючий тональний крем",
                ""
            )
        )
    }

    @Test
    fun dtoMapping_convertsNullFieldsSafely() {
        val dto = CosmeticDto(1, null, "  Hydra Serum  ", null, "invalid_price", null, null)
        val entity = dto.toEntity()

        assertEquals("Organic Care", entity.brand)
        assertEquals("Hydra Serum", entity.name)
        assertEquals(15.99, entity.price, 0.01)
    }

    @Test
    fun refreshCosmetics_savesRemoteItemsToDatabase() = runTest {
        val fakeDao = FakeCosmeticDao()
        val repo = CosmeticsRepository(fakeDao, FakeApiService())

        repo.refreshCosmetics()

        assertEquals(1, fakeDao.items.size)
        assertEquals("Fit Me Matte", fakeDao.items.first().name)
    }

    @Test
    fun toggleFavorite_invertsFavoriteFlag() = runTest {
        val fakeDao = FakeCosmeticDao()
        val initial = CosmeticEntity(
            1,
            "Purito",
            "Ceramide Cream",
            "cream",
            20.0,
            "Desc",
            "",
            isFavorite = false
        )
        fakeDao.insertAll(listOf(initial))

        val repo = CosmeticsRepository(fakeDao, FakeApiService())
        repo.toggleFavorite(initial)

        assertTrue(fakeDao.items.first().isFavorite)
    }
}