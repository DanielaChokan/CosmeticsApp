package com.example.cosmeticsapp.data.remote

import com.example.cosmeticsapp.data.local.CosmeticEntity
import com.google.gson.annotations.SerializedName

data class CosmeticDto(
    val id: Int,
    val brand: String?,
    val name: String?,
    @SerializedName("product_type") val productType: String?,
    val price: String?,
    val description: String?,
    @SerializedName("image_link") val imageLink: String?
) {
    fun toEntity(): CosmeticEntity = CosmeticEntity(
        id = id,
        brand = brand?.replaceFirstChar { it.uppercase() } ?: "Organic Care",
        name = name?.trim() ?: "Крем для обличчя",
        category = productType ?: "skincare",
        price = price?.toDoubleOrNull() ?: 15.99,
        description = description?.trim()?.ifEmpty { "Зволожувальний засіб із натуральними екстрактами." }
            ?: "Зволожувальний засіб із натуральними екстрактами.",
        imageUrl = imageLink ?: ""
    )
}