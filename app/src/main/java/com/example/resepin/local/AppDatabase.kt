package com.example.resepin.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

object FirebaseManager {

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = auth.currentUser != null
    val isAdmin: Boolean get() = auth.currentUser?.email == "admin@resepin.com"

    // ── Auth ──────────────────────────────────────────────────────────────────

    suspend fun register(name: String, email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!
            db.collection("users").document(user.uid).set(
                mapOf(
                    "name"      to name,
                    "email"     to email,
                    "role"      to "user",
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(user)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) { Result.failure(e) }
    }

    fun logout() = auth.signOut()

    // ── User Profile ──────────────────────────────────────────────────────────

    suspend fun getUserProfile(): Map<String, Any>? {
        val uid = currentUser?.uid ?: return null
        return try {
            db.collection("users").document(uid).get().await().data
        } catch (e: Exception) { null }
    }

    suspend fun updateProfile(name: String, email: String): Result<Unit> {
        val uid = currentUser?.uid ?: return Result.failure(Exception("Tidak login"))
        return try {
            db.collection("users").document(uid)
                .update(mapOf("name" to name, "email" to email)).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Resep Custom (Firestore) ───────────────────────────────────────────────

    // Flow realtime — otomatis update ketika ada perubahan di Firestore
    fun getResepFlow(): Flow<List<ResepItem>> = callbackFlow {
        val listener = db.collection("resep")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                val list = snap?.documents?.map { doc ->
                    ResepItem(
                        id        = doc.id,
                        nama      = doc.getString("nama") ?: "",
                        kategori  = doc.getString("kategori") ?: "",
                        bahan     = doc.getString("bahan") ?: "",
                        langkah   = doc.getString("langkah") ?: "",
                        gambarUrl = doc.getString("gambarUrl") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getAllResep(): Result<List<ResepItem>> {
        return try {
            val snap = db.collection("resep")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()
            Result.success(snap.documents.map { doc ->
                ResepItem(
                    id        = doc.id,
                    nama      = doc.getString("nama") ?: "",
                    kategori  = doc.getString("kategori") ?: "",
                    bahan     = doc.getString("bahan") ?: "",
                    langkah   = doc.getString("langkah") ?: "",
                    gambarUrl = doc.getString("gambarUrl") ?: "",
                    createdAt = doc.getLong("createdAt") ?: 0L
                )
            })
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addResep(
        nama: String, kategori: String, bahan: String,
        langkah: String, gambarUrl: String
    ): Result<String> {
        return try {
            val ref = db.collection("resep").add(
                mapOf(
                    "nama"      to nama,
                    "kategori"  to kategori,
                    "bahan"     to bahan,
                    "langkah"   to langkah,
                    "gambarUrl" to gambarUrl,
                    "createdAt" to System.currentTimeMillis(),
                    "buatanAdmin" to true
                )
            ).await()
            Result.success(ref.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateResep(
        id: String, nama: String, kategori: String,
        bahan: String, langkah: String, gambarUrl: String
    ): Result<Unit> {
        return try {
            db.collection("resep").document(id).update(
                mapOf(
                    "nama"      to nama,
                    "kategori"  to kategori,
                    "bahan"     to bahan,
                    "langkah"   to langkah,
                    "gambarUrl" to gambarUrl,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteResep(id: String): Result<Unit> {
        return try {
            db.collection("resep").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Kategori Custom ───────────────────────────────────────────────────────

    fun getKategoriFlow(): Flow<List<KategoriItem>> = callbackFlow {
        val listener = db.collection("kategori")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                val list = snap?.documents?.map { doc ->
                    KategoriItem(
                        id        = doc.id,
                        nama      = doc.getString("nama") ?: "",
                        deskripsi = doc.getString("deskripsi") ?: ""
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getAllKategori(): Result<List<KategoriItem>> {
        return try {
            val snap = db.collection("kategori").get().await()
            Result.success(snap.documents.map { doc ->
                KategoriItem(
                    id        = doc.id,
                    nama      = doc.getString("nama") ?: "",
                    deskripsi = doc.getString("deskripsi") ?: ""
                )
            })
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addKategori(nama: String, deskripsi: String): Result<String> {
        return try {
            val ref = db.collection("kategori").add(
                mapOf(
                    "nama"      to nama,
                    "deskripsi" to deskripsi,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateKategori(id: String, nama: String, deskripsi: String): Result<Unit> {
        return try {
            db.collection("kategori").document(id)
                .update(mapOf("nama" to nama, "deskripsi" to deskripsi)).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteKategori(id: String): Result<Unit> {
        return try {
            db.collection("kategori").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Filter resep berdasarkan kategori ─────────────────────────────────────

    suspend fun getResepByKategori(kategori: String): Result<List<ResepItem>> {
        return try {
            val snap = db.collection("resep")
                .whereEqualTo("kategori", kategori)
                .get().await()
            Result.success(snap.documents.map { doc ->
                ResepItem(
                    id        = doc.id,
                    nama      = doc.getString("nama") ?: "",
                    kategori  = doc.getString("kategori") ?: "",
                    bahan     = doc.getString("bahan") ?: "",
                    langkah   = doc.getString("langkah") ?: "",
                    gambarUrl = doc.getString("gambarUrl") ?: "",
                    createdAt = doc.getLong("createdAt") ?: 0L
                )
            })
        } catch (e: Exception) { Result.failure(e) }
    }
}

// ── Data models Firestore ─────────────────────────────────────────────────────

@Parcelize
data class ResepItem(
    val id: String = "",
    val nama: String = "",
    val kategori: String = "",
    val bahan: String = "",
    val langkah: String = "",
    val gambarUrl: String = "",
    val createdAt: Long = 0L
) : Parcelable {

    fun getBahanList(): List<String> =
        bahan.split(",").map { it.trim() }.filter { it.isNotBlank() }

    fun getLangkahList(): List<String> =
        langkah.split("\n").map { it.trim() }.filter { it.isNotBlank() }
}

data class KategoriItem(
    val id: String = "",
    val nama: String = "",
    val deskripsi: String = ""
)
