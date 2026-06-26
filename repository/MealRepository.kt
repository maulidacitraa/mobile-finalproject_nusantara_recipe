package com.example.resepin.repository

import com.example.resepin.api.ApiService
import com.example.resepin.local.FavoriteDao
import com.example.resepin.local.FavoriteEntity
import com.example.resepin.model.Meal
import com.example.resepin.model.MealCategory
import com.example.resepin.model.MealDetail
import com.example.resepin.util.Resource
import kotlinx.coroutines.flow.Flow

class MealRepository(
    private val api: ApiService,
    private val dao: FavoriteDao
) {

    // ── Remote ────────────────────────────────────────────────────────────────

    suspend fun searchMeals(query: String): Resource<List<Meal>> = safeCall {
        api.searchMeals(query).meals ?: emptyList()
    }

    suspend fun getMealDetail(id: String): Resource<MealDetail> = safeCall {
        // Langsung ambil dari MealDetailResponse — tidak perlu Gson manual
        api.getMealById(id).meals?.firstOrNull()
            ?: error("Resep tidak ditemukan")
    }

    suspend fun getCategories(): Resource<List<MealCategory>> = safeCall {
        api.getCategories().categories ?: emptyList()
    }

    suspend fun filterByCategory(category: String): Resource<List<Meal>> = safeCall {
        api.filterByCategory(category).meals ?: emptyList()
    }

    suspend fun getRandomMeal(): Resource<MealDetail> = safeCall {
        api.getRandomMeal().meals?.firstOrNull()
            ?: error("Tidak ada resep")
    }

    // ── Local (Room) ──────────────────────────────────────────────────────────

    fun getFavorites(): Flow<List<FavoriteEntity>> = dao.getAllFavorites()

    suspend fun addFavorite(fav: FavoriteEntity) = dao.insert(fav)

    suspend fun removeFavorite(id: String) = dao.deleteById(id)

    suspend fun isFavorite(id: String): Boolean = dao.countById(id) > 0

    // ── Helper ────────────────────────────────────────────────────────────────

    private suspend fun <T> safeCall(block: suspend () -> T): Resource<T> =
        try {
            Resource.Success(block())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
}