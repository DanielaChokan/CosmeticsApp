package com.example.cosmeticsapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface CosmeticsApiService {
    @GET("products.json")
    suspend fun getProducts(
        @Query("brand") brand: String = "maybelline"
    ): List<CosmeticDto>
}