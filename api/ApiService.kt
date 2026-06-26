package com.example.resepin.api

import com.example.resepin.model.CategoryResponse
import com.example.resepin.model.MealDetailResponse
import com.example.resepin.model.MealResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    // Cari resep berdasarkan nama
    @GET("search.php")
    suspend fun searchMeals(
        @Query("s") query: String
    ): MealResponse

    // Detail resep by ID — pakai MealDetailResponse agar ingredient tidak null
    @GET("lookup.php")
    suspend fun getMealById(
        @Query("i") id: String
    ): MealDetailResponse

    // Resep acak — pakai MealDetailResponse
    @GET("random.php")
    suspend fun getRandomMeal(): MealDetailResponse

    // Semua kategori
    @GET("categories.php")
    suspend fun getCategories(): CategoryResponse

    // Filter by kategori — hanya butuh nama & thumbnail (MealResponse)
    @GET("filter.php")
    suspend fun filterByCategory(
        @Query("c") category: String
    ): MealResponse
}