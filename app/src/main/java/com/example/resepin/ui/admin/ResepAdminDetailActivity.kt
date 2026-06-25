package com.example.resepin.ui.admin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.resepin.R
import com.example.resepin.StepAdapter
import com.example.resepin.databinding.ActivityResepAdminDetailBinding
import com.example.resepin.firebase.ResepItem
import com.example.resepin.util.gone
import com.example.resepin.util.visible

class ResepAdminDetailActivity : AppCompatActivity() {

    private lateinit var b: ActivityResepAdminDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityResepAdminDetailBinding.inflate(layoutInflater)
        setContentView(b.root)

        val resep = intent.getParcelableExtra<ResepItem>(EXTRA_RESEP)
            ?: run { finish(); return }

        b.btnBack.setOnClickListener { finish() }

        // Header
        b.tvTitle.text    = resep.nama
        b.tvKategori.text = resep.kategori

        // Gambar
        if (resep.gambarUrl.isNotBlank()) {
            Glide.with(this).load(resep.gambarUrl).centerCrop().into(b.ivMeal)
        } else {
            b.ivMeal.setImageResource(R.drawable.placeholder_food)
        }

        // Bahan-bahan
        val bahanList = resep.getBahanList()
        if (bahanList.isNotEmpty()) {
            b.rvBahan.apply {
                layoutManager = LinearLayoutManager(this@ResepAdminDetailActivity)
                adapter = BahanAdapter(bahanList)
                isNestedScrollingEnabled = false
            }
        } else {
            b.tvEmptyBahan.visible()
        }

        // Langkah memasak
        val langkahList = resep.getLangkahList()
        if (langkahList.isNotEmpty()) {
            b.rvLangkah.apply {
                layoutManager = LinearLayoutManager(this@ResepAdminDetailActivity)
                adapter = StepAdapter(langkahList)
                isNestedScrollingEnabled = false
            }
        } else {
            b.tvEmptyLangkah.visible()
        }
    }

    companion object {
        const val EXTRA_RESEP = "extra_resep"
    }
}
