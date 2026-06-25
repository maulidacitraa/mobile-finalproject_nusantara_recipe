package com.example.resepin.ui.admin

import android.content.Intent
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.os.Bundle
import com.example.resepin.databinding.ActivityAdminBinding
import com.example.resepin.databinding.ItemAdminKategoriBinding
import com.example.resepin.databinding.ItemAdminResepBinding
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.firebase.KategoriItem
import com.example.resepin.firebase.ResepItem
import com.example.resepin.util.gone
import com.example.resepin.util.toast
import com.example.resepin.util.visible
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize

class AdminActivity : AppCompatActivity() {

    private lateinit var b: ActivityAdminBinding

    private val resepList    = mutableListOf<ResepItem>()
    private val kategoriList = mutableListOf<KategoriItem>()
    private lateinit var resepAdapter: ResepAdminAdapter
    private lateinit var kategoriAdapter: KategoriAdminAdapter

    private var isResepTab = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnBack.setOnClickListener { finish() }
        setupAdapters()
        setupTabs()
        loadResep()
    }

    private fun setupAdapters() {
        resepAdapter = ResepAdminAdapter(
            resepList,
            onItemClick = { resep ->
                startActivity(
                    Intent(this, ResepAdminDetailActivity::class.java)
                        .putExtra(ResepAdminDetailActivity.EXTRA_RESEP, resep)
                )
            },
            onEdit   = { showResepDialog(it) },
            onDelete = { confirmDeleteResep(it) }
        )
        b.rvResep.layoutManager = LinearLayoutManager(this)
        b.rvResep.adapter = resepAdapter

        kategoriAdapter = KategoriAdminAdapter(
            kategoriList,
            onEdit   = { showKategoriDialog(it) },
            onDelete = { confirmDeleteKategori(it) }
        )
        b.rvKategori.layoutManager = LinearLayoutManager(this)
        b.rvKategori.adapter = kategoriAdapter
    }

    private fun setupTabs() {
        showTab(resep = true)
        b.tabResep.setOnClickListener    { showTab(resep = true);  loadResep() }
        b.tabKategori.setOnClickListener { showTab(resep = false); loadKategori() }
        b.fabAdd.setOnClickListener {
            if (isResepTab) showResepDialog(null)
            else showKategoriDialog(null)
        }
    }

    private fun showTab(resep: Boolean) {
        isResepTab = resep
        if (resep) {
            b.rvResep.visible();    b.rvKategori.gone()
            b.tvEmptyResep.gone();  b.tvEmptyKategori.gone()
            b.tabResep.setTextColor(getColor(com.example.resepin.R.color.primary))
            b.tabKategori.setTextColor(getColor(android.R.color.darker_gray))
        } else {
            b.rvKategori.visible(); b.rvResep.gone()
            b.tvEmptyResep.gone();  b.tvEmptyKategori.gone()
            b.tabKategori.setTextColor(getColor(com.example.resepin.R.color.primary))
            b.tabResep.setTextColor(getColor(android.R.color.darker_gray))
        }
    }

    // ── RESEP ─────────────────────────────────────────────────────────────────

    private fun loadResep() {
        b.progressBar.visible()
        lifecycleScope.launch {
            FirebaseManager.getAllResep().fold(
                onSuccess = { list ->
                    b.progressBar.gone()
                    resepList.clear(); resepList.addAll(list)
                    resepAdapter.notifyDataSetChanged()
                    if (list.isEmpty()) b.tvEmptyResep.visible() else b.tvEmptyResep.gone()
                },
                onFailure = { b.progressBar.gone(); toast("Gagal: ${it.message}") }
            )
        }
    }

    private fun showResepDialog(existing: ResepItem?) {
        val view = layoutInflater.inflate(com.example.resepin.R.layout.dialog_resep_form, null)
        val etNama     = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etNamaResep)
        val etKategori = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etKategoriResep)
        val etBahan    = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etBahan)
        val etLangkah  = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etLangkah)
        val etGambar   = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etGambarUrl)

        existing?.let {
            etNama.setText(it.nama)
            etKategori.setText(it.kategori)
            etBahan.setText(it.bahan)
            etLangkah.setText(it.langkah)
            etGambar.setText(it.gambarUrl)
        }

        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Tambah Resep" else "Edit Resep")
            .setView(view)
            .setPositiveButton(if (existing == null) "Tambah" else "Simpan") { _, _ ->
                val nama     = etNama.text.toString().trim()
                val kategori = etKategori.text.toString().trim()
                val bahan    = etBahan.text.toString().trim()
                val langkah  = etLangkah.text.toString().trim()
                val gambar   = etGambar.text.toString().trim()

                if (nama.isBlank()) { toast("Nama resep wajib diisi"); return@setPositiveButton }

                lifecycleScope.launch {
                    val result = if (existing == null)
                        FirebaseManager.addResep(nama, kategori, bahan, langkah, gambar)
                    else
                        FirebaseManager.updateResep(existing.id, nama, kategori, bahan, langkah, gambar)

                    result.fold(
                        onSuccess = {
                            toast(if (existing == null) "Resep berhasil ditambahkan ✓" else "Resep diperbarui ✓")
                            loadResep()
                        },
                        onFailure = { toast("Gagal: ${it.message}") }
                    )
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteResep(resep: ResepItem) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Resep")
            .setMessage("Yakin hapus \"${resep.nama}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    FirebaseManager.deleteResep(resep.id).fold(
                        onSuccess = { toast("Resep dihapus"); loadResep() },
                        onFailure = { toast("Gagal: ${it.message}") }
                    )
                }
            }
            .setNegativeButton("Batal", null).show()
    }

    // ── KATEGORI ──────────────────────────────────────────────────────────────

    private fun loadKategori() {
        b.progressBar.visible()
        lifecycleScope.launch {
            FirebaseManager.getAllKategori().fold(
                onSuccess = { list ->
                    b.progressBar.gone()
                    kategoriList.clear(); kategoriList.addAll(list)
                    kategoriAdapter.notifyDataSetChanged()
                    if (list.isEmpty()) b.tvEmptyKategori.visible() else b.tvEmptyKategori.gone()
                },
                onFailure = { b.progressBar.gone(); toast("Gagal: ${it.message}") }
            )
        }
    }

    private fun showKategoriDialog(existing: KategoriItem?) {
        val view = layoutInflater.inflate(com.example.resepin.R.layout.dialog_kategori_form, null)
        val etNama      = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etNamaKategori)
        val etDeskripsi = view.findViewById<android.widget.EditText>(com.example.resepin.R.id.etDeskripsi)

        existing?.let {
            etNama.setText(it.nama)
            etDeskripsi.setText(it.deskripsi)
        }

        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Tambah Kategori" else "Edit Kategori")
            .setView(view)
            .setPositiveButton(if (existing == null) "Tambah" else "Simpan") { _, _ ->
                val nama      = etNama.text.toString().trim()
                val deskripsi = etDeskripsi.text.toString().trim()
                if (nama.isBlank()) { toast("Nama kategori wajib diisi"); return@setPositiveButton }

                lifecycleScope.launch {
                    val result = if (existing == null)
                        FirebaseManager.addKategori(nama, deskripsi)
                    else
                        FirebaseManager.updateKategori(existing.id, nama, deskripsi)

                    result.fold(
                        onSuccess = {
                            toast(if (existing == null) "Kategori ditambahkan ✓" else "Kategori diperbarui ✓")
                            loadKategori()
                        },
                        onFailure = { toast("Gagal: ${it.message}") }
                    )
                }
            }
            .setNegativeButton("Batal", null).show()
    }

    private fun confirmDeleteKategori(kategori: KategoriItem) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kategori")
            .setMessage("Yakin hapus \"${kategori.nama}\"?\nResep dengan kategori ini tidak akan terhapus.")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    FirebaseManager.deleteKategori(kategori.id).fold(
                        onSuccess = { toast("Kategori dihapus"); loadKategori() },
                        onFailure = { toast("Gagal: ${it.message}") }
                    )
                }
            }
            .setNegativeButton("Batal", null).show()
    }
}

// ── Adapters ──────────────────────────────────────────────────────────────────

class ResepAdminAdapter(
    private val list: List<ResepItem>,
    private val onItemClick: (ResepItem) -> Unit,
    private val onEdit: (ResepItem) -> Unit,
    private val onDelete: (ResepItem) -> Unit
) : RecyclerView.Adapter<ResepAdminAdapter.VH>() {

    inner class VH(val b: ItemAdminResepBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, v: Int) =
        VH(ItemAdminResepBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun getItemCount() = list.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = list[pos]
        h.b.tvNamaResep.text     = item.nama
        h.b.tvKategoriResep.text = if (item.kategori.isBlank()) "Tanpa kategori" else item.kategori
        h.b.root.setOnClickListener        { onItemClick(item) }
        h.b.btnEdit.setOnClickListener     { onEdit(item) }
        h.b.btnDelete.setOnClickListener   { onDelete(item) }
    }
}

class KategoriAdminAdapter(
    private val list: List<KategoriItem>,
    private val onEdit: (KategoriItem) -> Unit,
    private val onDelete: (KategoriItem) -> Unit
) : RecyclerView.Adapter<KategoriAdminAdapter.VH>() {

    inner class VH(val b: ItemAdminKategoriBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, v: Int) =
        VH(ItemAdminKategoriBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun getItemCount() = list.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = list[pos]
        h.b.tvNamaKategori.text     = item.nama
        h.b.tvDeskripsiKategori.text = item.deskripsi.ifBlank { "Tidak ada deskripsi" }
        h.b.btnEdit.setOnClickListener   { onEdit(item) }
        h.b.btnDelete.setOnClickListener { onDelete(item) }
    }
}
