package com.example.resepin.ui.favorite

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.resepin.FavoriteAdapter
import com.example.resepin.ResepInApp
import com.example.resepin.api.RetrofitClient
import com.example.resepin.databinding.FragmentFavoriteBinding
import com.example.resepin.repository.MealRepository
import com.example.resepin.ui.detail.DetailActivity
import com.example.resepin.util.ViewModelFactory
import com.example.resepin.util.gone
import com.example.resepin.util.visible
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────

class FavoriteViewModel(private val repo: MealRepository) : ViewModel() {
    val favorites = repo.getFavorites().asLiveData()
    fun remove(id: String) { viewModelScope.launch { repo.removeFavorite(id) } }
}

// ── Fragment ──────────────────────────────────────────────────────────────────

class FavoriteFragment : Fragment() {

    private var _b: FragmentFavoriteBinding? = null
    private val b get() = _b!!

    private val vm: FavoriteViewModel by viewModels {
        ViewModelFactory {
            val app = requireActivity().application as ResepInApp
            FavoriteViewModel(MealRepository(RetrofitClient.apiService, app.database.favoriteDao()))
        }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentFavoriteBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = FavoriteAdapter(
            onItemClick   = { fav -> startActivity(Intent(requireContext(), DetailActivity::class.java)
                .putExtra(DetailActivity.EXTRA_ID, fav.idMeal)
                .putExtra(DetailActivity.EXTRA_TITLE, fav.strMeal)) },
            onDeleteClick = { fav -> vm.remove(fav.idMeal) }
        )
        b.rvFavorites.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            this.adapter = adapter; setHasFixedSize(true)
        }
        vm.favorites.observe(viewLifecycleOwner) { list ->
            if (list.isEmpty()) { b.rvFavorites.gone(); b.layoutEmpty.visible() }
            else { b.rvFavorites.visible(); b.layoutEmpty.gone(); adapter.submitList(list) }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
    companion object { const val TAG = "FavoriteFragment" }
}