package com.example.cosmeticsapp.data.repository

import androidx.lifecycle.LiveData
import com.example.cosmeticsapp.data.local.CosmeticDao
import com.example.cosmeticsapp.data.local.CosmeticEntity
import com.example.cosmeticsapp.data.remote.CosmeticsApiService

class CosmeticsRepository(
    private val dao: CosmeticDao,
    private val api: CosmeticsApiService
) {
    val allCosmetics: LiveData<List<CosmeticEntity>> = dao.getAllCosmetics()

    fun searchCosmetics(query: String): LiveData<List<CosmeticEntity>> {
        return dao.searchCosmetics(query)
    }

    fun getCosmeticById(id: Int): LiveData<CosmeticEntity> {
        return dao.getCosmeticById(id)
    }

    suspend fun refreshCosmetics() {
        try {
            val remoteData = api.getProducts().take(30)
            if (remoteData.isNotEmpty()) {
                dao.insertAll(remoteData.map { it.toEntity() })
            }
        } catch (e: Exception) {
            dao.insertAll(getFallbackData())
        }
    }

    suspend fun toggleFavorite(item: CosmeticEntity) {
        dao.updateCosmetic(item.copy(isFavorite = !item.isFavorite))
    }

    private fun getFallbackData(): List<CosmeticEntity> = listOf(
        CosmeticEntity(1, "Round Lab", "Mugwort Calming Cleanser", "cleanser", 18.50, "Заспокійлива пінка для вмивання з екстрактом полину.", ""),
        CosmeticEntity(2, "Purito", "Luminous Ceramide Moisturizer", "moisturizer", 22.00, "Відновлювальний крем із керамідами для захисту шкірного бар'єра.", ""),
        CosmeticEntity(3, "Dr. Ceuracle", "Hyal Reyouth Moist Sun SPF 50", "sunscreen", 24.90, "Легкий зволожувальний сонцезахисний крем із гіалуроновою кислотою.", ""),
        CosmeticEntity(4, "SKIN1004", "Madagascar Centella Ampoule", "serum", 19.80, "Концентрована сироватка з центеллою азіатською.", ""),
        CosmeticEntity(5, "The Ordinary", "Niacinamide 10% + Zinc 1%", "serum", 11.20, "Сироватка для регуляції себуму та вирівнювання тону шкіри.", "")
    )
}