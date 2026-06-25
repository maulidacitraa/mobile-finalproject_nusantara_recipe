package com.example.resepin.ui.search

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.resepin.MealAdapter
import com.example.resepin.ResepInApp
import com.example.resepin.api.RetrofitClient
import com.example.resepin.databinding.ActivitySearchBinding
import com.example.resepin.model.Meal
import com.example.resepin.repository.MealRepository
import com.example.resepin.ui.detail.DetailActivity
import com.example.resepin.util.Resource
import com.example.resepin.util.ViewModelFactory
import com.example.resepin.util.gone
import com.example.resepin.util.visible
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────

class SearchViewModel(private val repo: MealRepository) : ViewModel() {

    private val _results = MutableLiveData<Resource<List<Meal>>>(Resource.Success(emptyList()))
    val results: LiveData<Resource<List<Meal>>> = _results

    private var job: Job? = null

    fun search(q: String) {
        if (q.isBlank()) { _results.value = Resource.Success(emptyList()); return }
        job?.cancel()
        job = viewModelScope.launch {
            delay(400)   // debounce
            _results.value = Resource.Loading
            _results.value = repo.searchMeals(q)
        }
    }
}

// ── Activity ──────────────────────────────────────────────────────────────────

class SearchActivity : AppCompatActivity() {

    private lateinit var b: ActivitySearchBinding

    private val vm: SearchViewModel by viewModels {
        ViewModelFactory {
            val app = application as ResepInApp
            SearchViewModel(MealRepository(RetrofitClient.apiService, app.database.favoriteDao()))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnBack.setOnClickListener { finish() }
        b.etSearch.requestFocus()

        val adapter = MealAdapter { meal ->
            startActivity(
                Intent(this, DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_ID, meal.idMeal)
                    .putExtra(DetailActivity.EXTRA_TITLE, meal.strMeal)
            )
        }
        b.rvResults.apply {
            layoutManager = GridLayoutManager(this@SearchActivity, 2)
            this.adapter = adapter; setHasFixedSize(true)
        }

        b.etSearch.doOnTextChanged { text, _, _, _ -> vm.search(text.toString()) }

        vm.results.observe(this) { res ->
            when (res) {
                is Resource.Loading -> { b.progressBar.visible(); b.rvResults.gone(); b.layoutEmpty.gone() }
                is Resource.Success -> {
                    b.progressBar.gone()
                    if (res.data.isEmpty()) { b.rvResults.gone(); b.layoutEmpty.visible() }
                    else { b.rvResults.visible(); b.layoutEmpty.gone(); adapter.submitList(res.data) }
                }
                is Resource.Error -> { b.progressBar.gone(); b.layoutEmpty.visible(); b.tvEmpty.text = res.message }
            }
        }
    }
}