package com.example.resepin.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.resepin.IngredientAdapter
import com.example.resepin.R
import com.example.resepin.ResepInApp
import com.example.resepin.StepAdapter
import com.example.resepin.api.RetrofitClient
import com.example.resepin.databinding.ActivityDetailBinding
import com.example.resepin.databinding.DialogKomentarBinding
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.firebase.KomentarItem
import com.example.resepin.firebase.KomentarManager
import com.example.resepin.local.FavoriteEntity
import com.example.resepin.model.MealDetail
import com.example.resepin.repository.MealRepository
import com.example.resepin.util.Resource
import com.example.resepin.util.ViewModelFactory
import com.example.resepin.util.gone
import com.example.resepin.util.toast
import com.example.resepin.util.visible
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────

class DetailViewModel(private val repo: MealRepository) : ViewModel() {

    private val _detail = MutableLiveData<Resource<MealDetail>>()
    val detail: LiveData<Resource<MealDetail>> = _detail

    private val _isFavorite = MutableLiveData(false)
    val isFavorite: LiveData<Boolean> = _isFavorite

    // Komentar realtime
    private var _mealId = ""
    val komentar: LiveData<List<KomentarItem>> get() = _komentarLive
    private var _komentarLive = MutableLiveData<List<KomentarItem>>(emptyList())

    private val _rataRating = MutableLiveData(0.0)
    val rataRating: LiveData<Double> = _rataRating

    private val _sudahKomentar = MutableLiveData(false)
    val sudahKomentar: LiveData<Boolean> = _sudahKomentar

    fun load(id: String) {
        _mealId = id
        viewModelScope.launch {
            _detail.value = Resource.Loading
            val res = repo.getMealDetail(id)
            _detail.value = res
            if (res is Resource.Success) {
                _isFavorite.value = repo.isFavorite(id)
            }
        }
        // Subscribe komentar realtime
        viewModelScope.launch {
            KomentarManager.getKomentarFlow(id).collect { list ->
                _komentarLive.postValue(list)
                val avg = if (list.isEmpty()) 0.0
                          else list.sumOf { it.rating }.toDouble() / list.size
                _rataRating.postValue(avg)
            }
        }
        viewModelScope.launch {
            _sudahKomentar.value = KomentarManager.sudahKomentar(id)
        }
    }

    fun toggleFav(meal: MealDetail) {
        viewModelScope.launch {
            if (repo.isFavorite(meal.idMeal)) {
                repo.removeFavorite(meal.idMeal)
                _isFavorite.value = false
            } else {
                repo.addFavorite(
                    FavoriteEntity(
                        idMeal       = meal.idMeal,
                        strMeal      = meal.strMeal,
                        strMealThumb = meal.strMealThumb ?: "",
                        strCategory  = meal.strCategory ?: ""
                    )
                )
                _isFavorite.value = true
            }
        }
    }

    fun tambahKomentar(isi: String, rating: Int, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = KomentarManager.addKomentar(_mealId, isi, rating)
            result.fold(
                onSuccess = {
                    _sudahKomentar.value = true
                    onResult(true, "Komentar berhasil ditambahkan ✓")
                },
                onFailure = { onResult(false, it.message ?: "Gagal") }
            )
        }
    }

    fun editKomentar(id: String, isi: String, rating: Int, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = KomentarManager.editKomentar(id, isi, rating)
            result.fold(
                onSuccess = { onResult(true, "Komentar diperbarui ✓") },
                onFailure = { onResult(false, it.message ?: "Gagal") }
            )
        }
    }

    fun hapusKomentar(id: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = KomentarManager.deleteKomentar(id)
            result.fold(
                onSuccess = { onResult(true, "Komentar dihapus") },
                onFailure = { onResult(false, it.message ?: "Gagal") }
            )
        }
    }
}

// ── Activity ──────────────────────────────────────────────────────────────────

class DetailActivity : AppCompatActivity() {

    private lateinit var b: ActivityDetailBinding
    private lateinit var komentarAdapter: KomentarAdapter

    private val vm: DetailViewModel by viewModels {
        ViewModelFactory {
            val app = application as ResepInApp
            DetailViewModel(MealRepository(RetrofitClient.apiService, app.database.favoriteDao()))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(b.root)

        val id    = intent.getStringExtra(EXTRA_ID)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: ""

        if (id == null) { toast("ID resep tidak ditemukan"); finish(); return }

        b.tvTitle.text = title
        b.btnBack.setOnClickListener { finish() }

        b.btnShare.setOnClickListener {
            val meal = (vm.detail.value as? Resource.Success)?.data
            if (meal == null) {
                toast("Data resep belum dimuat")
                return@setOnClickListener
            }
            val shareText = "Coba resep *${meal.strMeal}* di ResepIn! 🍴\n\n" +
                    "Kategori: ${meal.strCategory ?: "-"}\n" +
                    "Asal: ${meal.strArea ?: "-"}\n\n" +
                    "Download ResepIn sekarang!"

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Resep"))
        }

        setupKomentarRv()
        vm.load(id)
        setupObservers()
    }

    private fun setupKomentarRv() {
        komentarAdapter = KomentarAdapter(
            onEdit   = { komentar -> showDialogKomentar(komentar) },
            onDelete = { komentar -> konfirmasiHapus(komentar) }
        )
        b.rvKomentar.apply {
            layoutManager = LinearLayoutManager(this@DetailActivity)
            adapter = komentarAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupObservers() {
        vm.detail.observe(this) { res ->
            when (res) {
                is Resource.Loading -> { b.progressBar.visible(); b.scrollContent.gone() }
                is Resource.Error   -> { b.progressBar.gone(); toast("Gagal: ${res.message}") }
                is Resource.Success -> {
                    b.progressBar.gone(); b.scrollContent.visible()
                    bindMeal(res.data)
                }
            }
        }

        vm.isFavorite.observe(this) { isFav ->
            b.fabFavorite.setImageResource(
                if (isFav) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
            )
        }

        // Komentar
        vm.komentar.observe(this) { list ->
            komentarAdapter.submitList(list)
            b.tvJumlahKomentar.text = "${list.size} Ulasan"
            if (list.isEmpty()) b.tvEmptyKomentar.visible() else b.tvEmptyKomentar.gone()
        }

        // Rata-rata rating
        vm.rataRating.observe(this) { avg ->
            b.ratingBarAvg.rating = avg.toFloat()
            b.tvRatingAvg.text    = if (avg == 0.0) "Belum ada rating"
                                    else String.format("%.1f / 5.0", avg)
        }

        // Tombol tambah komentar
        vm.sudahKomentar.observe(this) { sudah ->
            if (!FirebaseManager.isLoggedIn) {
                b.btnTambahKomentar.text = "Login untuk memberi ulasan"
                b.btnTambahKomentar.setOnClickListener { toast("Silakan login terlebih dahulu") }
            } else if (sudah) {
                b.btnTambahKomentar.text = "✓ Sudah memberi ulasan"
                b.btnTambahKomentar.isEnabled = false
            } else {
                b.btnTambahKomentar.text = "✍️ Tulis Ulasan"
                b.btnTambahKomentar.isEnabled = true
                b.btnTambahKomentar.setOnClickListener { showDialogKomentar(null) }
            }
        }
    }

    private fun bindMeal(meal: MealDetail) {
        b.tvTitle.text    = meal.strMeal
        b.tvCategory.text = meal.strCategory ?: "-"
        b.tvArea.text     = meal.strArea ?: "-"

        val tags = meal.strTags?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }
        if (!tags.isNullOrEmpty()) { b.tvTags.text = tags.joinToString(" • "); b.tvTags.visible() }
        else b.tvTags.gone()

        Glide.with(this).load(meal.strMealThumb)
            .placeholder(R.drawable.placeholder_food).centerCrop().into(b.ivMeal)

        val ingredients = meal.getIngredients()
        if (ingredients.isNotEmpty()) {
            b.rvIngredients.apply {
                layoutManager = LinearLayoutManager(this@DetailActivity)
                adapter = IngredientAdapter(ingredients)
                isNestedScrollingEnabled = false
            }
        }

        val steps = meal.getSteps()
        if (steps.isNotEmpty()) {
            b.rvSteps.apply {
                layoutManager = LinearLayoutManager(this@DetailActivity)
                adapter = StepAdapter(steps)
                isNestedScrollingEnabled = false
            }
        }

        if (!meal.strYoutube.isNullOrBlank()) {
            b.btnYoutube.visible()
            b.btnYoutube.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(meal.strYoutube)))
            }
        } else b.btnYoutube.gone()

        b.btnShare.setOnClickListener {
            val mealName = meal.strMeal
            val shareText = "Coba resep *${mealName}* di ResepIn! 🍴\n\n" +
                    "Kategori: ${meal.strCategory ?: "-"}\n" +
                    "Asal: ${meal.strArea ?: "-"}\n\n" +
                    "Download ResepIn sekarang!"

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Resep"))
        }

        b.fabFavorite.setOnClickListener { vm.toggleFav(meal) }
    }

    // ── Dialog tambah / edit komentar ─────────────────────────────────────────

    private fun showDialogKomentar(existing: KomentarItem?) {
        val dialogBinding = DialogKomentarBinding.inflate(LayoutInflater.from(this))

        existing?.let {
            dialogBinding.etKomentar.setText(it.isi)
            dialogBinding.ratingInput.rating = it.rating.toFloat()
        }

        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Tulis Ulasan" else "Edit Ulasan")
            .setView(dialogBinding.root)
            .setPositiveButton(if (existing == null) "Kirim" else "Simpan") { _, _ ->
                val isi    = dialogBinding.etKomentar.text.toString().trim()
                val rating = dialogBinding.ratingInput.rating.toInt()

                if (isi.isBlank()) { toast("Ulasan tidak boleh kosong"); return@setPositiveButton }
                if (rating == 0)   { toast("Pilih rating bintang"); return@setPositiveButton }

                if (existing == null) {
                    vm.tambahKomentar(isi, rating) { ok, msg -> toast(msg) }
                } else {
                    vm.editKomentar(existing.id, isi, rating) { ok, msg -> toast(msg) }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiHapus(komentar: KomentarItem) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Ulasan")
            .setMessage("Yakin ingin menghapus ulasan ini?")
            .setPositiveButton("Hapus") { _, _ ->
                vm.hapusKomentar(komentar.id) { ok, msg -> toast(msg) }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    companion object {
        const val EXTRA_ID    = "extra_meal_id"
        const val EXTRA_TITLE = "extra_meal_title"
    }
}
