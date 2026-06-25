package com.example.resepin.ui.category

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.resepin.CategoryAdapter
import com.example.resepin.MealAdapter
import com.example.resepin.ResepInApp
import com.example.resepin.api.RetrofitClient
import com.example.resepin.databinding.ActivityCategoryDetailBinding
import com.example.resepin.databinding.FragmentCategoryBinding
import com.example.resepin.model.Meal
import com.example.resepin.model.MealCategory
import com.example.resepin.repository.MealRepository
import com.example.resepin.ui.detail.DetailActivity
import com.example.resepin.util.Resource
import com.example.resepin.util.ViewModelFactory
import com.example.resepin.util.gone
import com.example.resepin.util.visible
import kotlinx.coroutines.launch
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

// ── ViewModel ─────────────────────────────────────────────────────────────────

class CategoryViewModel(private val repo: MealRepository) : ViewModel() {

    private val _categories = MutableLiveData<Resource<List<MealCategory>>>()
    val categories: LiveData<Resource<List<MealCategory>>> = _categories

    private val _meals = MutableLiveData<Resource<List<Meal>>>()
    val meals: LiveData<Resource<List<Meal>>> = _meals

    init { loadCategories() }

    fun loadCategories() {
        viewModelScope.launch {
            _categories.value = Resource.Loading
            _categories.value = repo.getCategories()
        }
    }

    fun loadByCategory(cat: String) {
        viewModelScope.launch {
            _meals.value = Resource.Loading
            _meals.value = repo.filterByCategory(cat)
        }
    }
}

// ── Fragment ──────────────────────────────────────────────────────────────────

class CategoryFragment : Fragment() {

    private var _b: FragmentCategoryBinding? = null
    private val b get() = _b!!

    private val vm: CategoryViewModel by viewModels {
        ViewModelFactory {
            val app = requireActivity().application as ResepInApp
            CategoryViewModel(MealRepository(RetrofitClient.apiService, app.database.favoriteDao()))
        }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentCategoryBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = CategoryAdapter { cat ->
            startActivity(
                Intent(requireContext(), CategoryDetailActivity::class.java)
                    .putExtra(CategoryDetailActivity.EXTRA_CATEGORY, cat.strCategory)
            )
        }
        b.rvCategories.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            this.adapter = adapter; setHasFixedSize(true)
        }
        vm.categories.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> { b.shimmer.startShimmer(); b.shimmer.visible(); b.rvCategories.gone() }
                is Resource.Success -> { b.shimmer.stopShimmer(); b.shimmer.gone(); b.rvCategories.visible(); adapter.submitList(res.data) }
                is Resource.Error   -> { b.shimmer.stopShimmer(); b.shimmer.gone(); b.tvError.visible(); b.tvError.text = res.message }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
    companion object { const val TAG = "CategoryFragment" }
}

// ── Detail Activity ───────────────────────────────────────────────────────────

class CategoryDetailActivity : AppCompatActivity() {

    private lateinit var b: ActivityCategoryDetailBinding

    private val vm: CategoryViewModel by viewModels {
        ViewModelFactory {
            val app = application as ResepInApp
            CategoryViewModel(MealRepository(RetrofitClient.apiService, app.database.favoriteDao()))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCategoryDetailBinding.inflate(layoutInflater)
        setContentView(b.root)

        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: return finish()
        b.tvTitle.text = category
        b.btnBack.setOnClickListener { finish() }

        val adapter = MealAdapter { meal ->
            startActivity(
                Intent(this, DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_ID, meal.idMeal)
                    .putExtra(DetailActivity.EXTRA_TITLE, meal.strMeal)
            )
        }
        b.rvMeals.apply {
            layoutManager = GridLayoutManager(this@CategoryDetailActivity, 2)
            this.adapter = adapter; setHasFixedSize(true)
        }

        vm.loadByCategory(category)
        vm.meals.observe(this) { res ->
            when (res) {
                is Resource.Loading -> { b.progressBar.visible(); b.rvMeals.gone(); b.tvError.gone() }
                is Resource.Success -> { b.progressBar.gone(); b.rvMeals.visible(); adapter.submitList(res.data) }
                is Resource.Error   -> { b.progressBar.gone(); b.tvError.visible(); b.tvError.text = res.message }
            }
        }
    }

    companion object { const val EXTRA_CATEGORY = "extra_category" }
}