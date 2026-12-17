package com.example.cosmeticsapp.data.local

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface CosmeticDao {
    @Query("SELECT * FROM cosmetics ORDER BY id ASC")
    fun getAllCosmetics(): LiveData<List<CosmeticEntity>>

    @Query("SELECT * FROM cosmetics WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchCosmetics(query: String): LiveData<List<CosmeticEntity>>

    @Query("SELECT * FROM cosmetics WHERE id = :itemId")
    fun getCosmeticById(itemId: Int): LiveData<CosmeticEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CosmeticEntity>)

    @Update
    suspend fun updateCosmetic(item: CosmeticEntity)

    @Query("DELETE FROM cosmetics")
    suspend fun clearAll()
}