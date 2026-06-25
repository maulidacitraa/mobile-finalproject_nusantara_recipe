package com.example.resepin.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Entity ────────────────────────────────────────────────────────────────────

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_meal")      val idMeal: String,
    @ColumnInfo(name = "str_meal")     val strMeal: String,
    @ColumnInfo(name = "str_thumb")    val strMealThumb: String,
    @ColumnInfo(name = "str_category") val strCategory: String,
    @ColumnInfo(name = "saved_at")     val savedAt: Long = System.currentTimeMillis()
)

// ── DAO ───────────────────────────────────────────────────────────────────────

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY saved_at DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id_meal = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM favorites WHERE id_meal = :id")
    suspend fun countById(id: String): Int
}

// ── Database ──────────────────────────────────────────────────────────────────

@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "resepin.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}