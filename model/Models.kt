package com.example.resepin.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

// ── Response wrappers ─────────────────────────────────────────────────────────

data class MealResponse(
    @SerializedName("meals") val meals: List<Meal>?
)

// Wrapper khusus untuk detail — agar Gson langsung mapping ke MealDetail
data class MealDetailResponse(
    @SerializedName("meals") val meals: List<MealDetail>?
)

data class CategoryResponse(
    @SerializedName("categories") val categories: List<MealCategory>?
)

// ── Meal ringkas (untuk list/filter) ──────────────────────────────────────────

@Parcelize
data class Meal(
    @SerializedName("idMeal")       val idMeal: String,
    @SerializedName("strMeal")      val strMeal: String,
    @SerializedName("strMealThumb") val strMealThumb: String,
    @SerializedName("strCategory")  val strCategory: String? = null,
    @SerializedName("strArea")      val strArea: String? = null
) : Parcelable

// ── Kategori ──────────────────────────────────────────────────────────────────

@Parcelize
data class MealCategory(
    @SerializedName("idCategory")             val idCategory: String,
    @SerializedName("strCategory")            val strCategory: String,
    @SerializedName("strCategoryThumb")       val strCategoryThumb: String,
    @SerializedName("strCategoryDescription") val strCategoryDescription: String
) : Parcelable

// ── Detail lengkap ────────────────────────────────────────────────────────────

data class MealDetail(
    @SerializedName("idMeal")          val idMeal: String,
    @SerializedName("strMeal")         val strMeal: String,
    @SerializedName("strCategory")     val strCategory: String?,
    @SerializedName("strArea")         val strArea: String?,
    @SerializedName("strInstructions") val strInstructions: String?,  // nullable!
    @SerializedName("strMealThumb")    val strMealThumb: String?,
    @SerializedName("strYoutube")      val strYoutube: String?,
    @SerializedName("strTags")         val strTags: String?,
    @SerializedName("strSource")       val strSource: String?,
    // Ingredients 1–20
    @SerializedName("strIngredient1")  val strIngredient1: String?,
    @SerializedName("strIngredient2")  val strIngredient2: String?,
    @SerializedName("strIngredient3")  val strIngredient3: String?,
    @SerializedName("strIngredient4")  val strIngredient4: String?,
    @SerializedName("strIngredient5")  val strIngredient5: String?,
    @SerializedName("strIngredient6")  val strIngredient6: String?,
    @SerializedName("strIngredient7")  val strIngredient7: String?,
    @SerializedName("strIngredient8")  val strIngredient8: String?,
    @SerializedName("strIngredient9")  val strIngredient9: String?,
    @SerializedName("strIngredient10") val strIngredient10: String?,
    @SerializedName("strIngredient11") val strIngredient11: String?,
    @SerializedName("strIngredient12") val strIngredient12: String?,
    @SerializedName("strIngredient13") val strIngredient13: String?,
    @SerializedName("strIngredient14") val strIngredient14: String?,
    @SerializedName("strIngredient15") val strIngredient15: String?,
    @SerializedName("strIngredient16") val strIngredient16: String?,
    @SerializedName("strIngredient17") val strIngredient17: String?,
    @SerializedName("strIngredient18") val strIngredient18: String?,
    @SerializedName("strIngredient19") val strIngredient19: String?,
    @SerializedName("strIngredient20") val strIngredient20: String?,
    // Measures 1–20
    @SerializedName("strMeasure1")  val strMeasure1: String?,
    @SerializedName("strMeasure2")  val strMeasure2: String?,
    @SerializedName("strMeasure3")  val strMeasure3: String?,
    @SerializedName("strMeasure4")  val strMeasure4: String?,
    @SerializedName("strMeasure5")  val strMeasure5: String?,
    @SerializedName("strMeasure6")  val strMeasure6: String?,
    @SerializedName("strMeasure7")  val strMeasure7: String?,
    @SerializedName("strMeasure8")  val strMeasure8: String?,
    @SerializedName("strMeasure9")  val strMeasure9: String?,
    @SerializedName("strMeasure10") val strMeasure10: String?,
    @SerializedName("strMeasure11") val strMeasure11: String?,
    @SerializedName("strMeasure12") val strMeasure12: String?,
    @SerializedName("strMeasure13") val strMeasure13: String?,
    @SerializedName("strMeasure14") val strMeasure14: String?,
    @SerializedName("strMeasure15") val strMeasure15: String?,
    @SerializedName("strMeasure16") val strMeasure16: String?,
    @SerializedName("strMeasure17") val strMeasure17: String?,
    @SerializedName("strMeasure18") val strMeasure18: String?,
    @SerializedName("strMeasure19") val strMeasure19: String?,
    @SerializedName("strMeasure20") val strMeasure20: String?
) {
    fun getIngredients(): List<IngredientItem> {
        val names = listOf(
            strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
            strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
            strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15,
            strIngredient16, strIngredient17, strIngredient18, strIngredient19, strIngredient20
        )
        val measures = listOf(
            strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
            strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
            strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15,
            strMeasure16, strMeasure17, strMeasure18, strMeasure19, strMeasure20
        )
        return names.zip(measures)
            .filter { (name, _) -> !name.isNullOrBlank() }
            .map { (name, measure) ->
                IngredientItem(name!!.trim(), measure?.trim() ?: "")
            }
    }

    fun getSteps(): List<String> =
        strInstructions
            ?.split(Regex("\\r?\\n"))    // handle \r\n dan \n
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
}

// ── Helper ────────────────────────────────────────────────────────────────────

data class IngredientItem(val name: String, val measure: String)