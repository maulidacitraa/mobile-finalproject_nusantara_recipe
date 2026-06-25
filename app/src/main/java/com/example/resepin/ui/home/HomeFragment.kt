package com.example.resepin.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.resepin.MealAdapter
import com.example.resepin.R
import com.example.resepin.ResepInApp
import com.example.resepin.api.RetrofitClient
import com.example.resepin.databinding.FragmentHomeBinding
import com.example.resepin.databinding.ItemResepAdminBinding
import com.example.resepin.firebase.ResepItem
import com.example.resepin.repository.MealRepository
import com.example.resepin.ui.admin.ResepAdminDetailActivity
import com.example.resepin.ui.detail.DetailActivity
import com.example.resepin.ui.search.SearchActivity
import com.example.resepin.util.Resource
import com.example.resepin.util.ViewModelFactory
import com.example.resepin.util.gone
import com.example.resepin.util.visible

class HomeFragment : Fragment() {

    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!

    private val vm: HomeViewModel by viewModels {
        ViewModelFactory {
            val app = requireActivity().application as ResepInApp
            HomeViewModel(MealRepository(RetrofitClient.apiService, app.database.favoriteDao()))
        }
    }

    private lateinit var mealAdapter: MealAdapter
    private lateinit var resepAdminAdapter: ResepAdminHomeAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentHomeBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRv()
        observe()
        listeners()
    }

    private fun setupRv() {
        // Grid resep TheMealDB
        mealAdapter = MealAdapter { meal ->
            startActivity(
                Intent(requireContext(), DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_ID, meal.idMeal)
                    .putExtra(DetailActivity.EXTRA_TITLE, meal.strMeal)
            )
        }
        b.rvMeals.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = mealAdapter
            setHasFixedSize(true)
        }

        // Horizontal resep admin
        resepAdminAdapter = ResepAdminHomeAdapter { resep ->
            startActivity(
                Intent(requireContext(), ResepAdminDetailActivity::class.java)
                    .putExtra(ResepAdminDetailActivity.EXTRA_RESEP, resep)
            )
        }
        b.rvResepAdmin.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = resepAdminAdapter
        }
    }

    private fun observe() {
        // Hero banner
        vm.random.observe(viewLifecycleOwner) { res ->
            if (res is Resource.Success) {
                val d = res.data
                b.tvHeroTitle.text    = d.strMeal
                b.tvHeroCategory.text = "${d.strCategory} • ${d.strArea}"
                Glide.with(this).load(d.strMealThumb).centerCrop().into(b.ivHero)
                b.cardHero.setOnClickListener {
                    startActivity(
                        Intent(requireContext(), DetailActivity::class.java)
                            .putExtra(DetailActivity.EXTRA_ID, d.idMeal)
                            .putExtra(DetailActivity.EXTRA_TITLE, d.strMeal)
                    )
                }
            }
        }

        // Resep populer TheMealDB
        vm.popular.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> {
                    b.shimmerMeals.startShimmer(); b.shimmerMeals.visible()
                    b.rvMeals.gone(); b.tvError.gone()
                }
                is Resource.Success -> {
                    b.shimmerMeals.stopShimmer(); b.shimmerMeals.gone()
                    b.rvMeals.visible(); mealAdapter.submitList(res.data)
                }
                is Resource.Error -> {
                    b.shimmerMeals.stopShimmer(); b.shimmerMeals.gone()
                    b.tvError.visible(); b.tvError.text = res.message
                }
            }
        }

        // Resep admin dari Firebase
        vm.resepAdmin.observe(viewLifecycleOwner) { list ->
            if (list.isEmpty()) {
                b.sectionResepAdmin.gone()
            } else {
                b.sectionResepAdmin.visible()
                resepAdminAdapter.submitList(list)
            }
        }
    }

    private fun listeners() {
        b.swipeRefresh.setOnRefreshListener {
            vm.loadPopular(); vm.loadRandom()
            b.swipeRefresh.isRefreshing = false
        }
        b.cardSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
    companion object { const val TAG = "HomeFragment" }
}

// ── Adapter resep admin (horizontal card) ─────────────────────────────────────

class ResepAdminHomeAdapter(
    private val onClick: (ResepItem) -> Unit
) : RecyclerView.Adapter<ResepAdminHomeAdapter.VH>() {

    private val list = mutableListOf<ResepItem>()

    fun submitList(newList: List<ResepItem>) {
        list.clear(); list.addAll(newList)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemResepAdminBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, v: Int) =
        VH(ItemResepAdminBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun getItemCount() = list.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = list[pos]
        h.b.tvNama.text     = item.nama
        h.b.tvKategori.text = item.kategori.ifBlank { "Resep Spesial" }
        if (item.gambarUrl.isNotBlank()) {
            Glide.with(h.b.root).load(item.gambarUrl).centerCrop().into(h.b.ivGambar)
        } else {
            h.b.ivGambar.setImageResource(R.drawable.placeholder_food)
        }
        h.b.root.setOnClickListener { onClick(item) }
    }
}
