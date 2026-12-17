package com.example.cosmeticsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cosmetics")
data class CosmeticEntity(
    @PrimaryKey val id: Int,
    val brand: String,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    val imageUrl: String,
    val isFavorite: Boolean = false
)