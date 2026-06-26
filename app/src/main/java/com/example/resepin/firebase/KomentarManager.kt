package com.example.resepin.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class KomentarItem(
    val id: String = "",
    val mealId: String = "",
    val userId: String = "",
    val userName: String = "",
    val isi: String = "",
    val rating: Int = 0,          // 1–5 bintang
    val createdAt: Long = 0L,
    val isOwner: Boolean = false  // true jika komentar milik user yg login
)

object KomentarManager {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseManager.auth

    // ── Realtime listener komentar per resep ──────────────────────────────────

    fun getKomentarFlow(mealId: String): Flow<List<KomentarItem>> = callbackFlow {
        val listener = db.collection("komentar")
            .whereEqualTo("mealId", mealId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                val currentUid = auth.currentUser?.uid ?: ""
                val list = snap?.documents?.mapNotNull { doc ->
                    KomentarItem(
                        id        = doc.id,
                        mealId    = doc.getString("mealId") ?: return@mapNotNull null,
                        userId    = doc.getString("userId") ?: "",
                        userName  = doc.getString("userName") ?: "Anonim",
                        isi       = doc.getString("isi") ?: "",
                        rating    = (doc.getLong("rating") ?: 0L).toInt(),
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        isOwner   = doc.getString("userId") == currentUid
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // ── Tambah komentar ───────────────────────────────────────────────────────

    suspend fun addKomentar(
        mealId: String,
        isi: String,
        rating: Int
    ): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(Exception("Harus login untuk memberi komentar"))
        if (isi.isBlank())
            return Result.failure(Exception("Komentar tidak boleh kosong"))
        if (rating !in 1..5)
            return Result.failure(Exception("Rating harus antara 1–5"))

        return try {
            // Ambil nama dari Firestore profile
            val profile = FirebaseManager.getUserProfile()
            val userName = profile?.get("name") as? String
                ?: user.email?.substringBefore("@") ?: "Pengguna"

            db.collection("komentar").add(
                mapOf(
                    "mealId"    to mealId,
                    "userId"    to user.uid,
                    "userName"  to userName,
                    "isi"       to isi.trim(),
                    "rating"    to rating,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Edit komentar (hanya milik sendiri) ───────────────────────────────────

    suspend fun editKomentar(
        komentarId: String,
        isi: String,
        rating: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(Exception("Harus login"))
        if (isi.isBlank())
            return Result.failure(Exception("Komentar tidak boleh kosong"))

        return try {
            // Verifikasi kepemilikan
            val doc = db.collection("komentar").document(komentarId).get().await()
            if (doc.getString("userId") != uid)
                return Result.failure(Exception("Tidak bisa edit komentar orang lain"))

            db.collection("komentar").document(komentarId).update(
                mapOf(
                    "isi"       to isi.trim(),
                    "rating"    to rating,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Hapus komentar (milik sendiri atau admin) ─────────────────────────────

    suspend fun deleteKomentar(komentarId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(Exception("Harus login"))

        return try {
            val doc = db.collection("komentar").document(komentarId).get().await()
            val isOwner = doc.getString("userId") == uid
            val isAdmin = FirebaseManager.isAdmin

            if (!isOwner && !isAdmin)
                return Result.failure(Exception("Tidak bisa hapus komentar orang lain"))

            db.collection("komentar").document(komentarId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Rata-rata rating per resep ────────────────────────────────────────────

    suspend fun getRataRating(mealId: String): Double {
        return try {
            val snap = db.collection("komentar")
                .whereEqualTo("mealId", mealId)
                .get().await()
            if (snap.isEmpty) return 0.0
            val total = snap.documents.sumOf { (it.getLong("rating") ?: 0L).toInt() }
            total.toDouble() / snap.size()
        } catch (e: Exception) { 0.0 }
    }

    // ── Cek apakah user sudah pernah komentar di resep ini ───────────────────

    suspend fun sudahKomentar(mealId: String): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            val snap = db.collection("komentar")
                .whereEqualTo("mealId", mealId)
                .whereEqualTo("userId", uid)
                .get().await()
            !snap.isEmpty
        } catch (e: Exception) { false }
    }
}
