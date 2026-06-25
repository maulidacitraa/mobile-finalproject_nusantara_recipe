package com.example.resepin.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.model.Meal
import com.example.resepin.model.MealDetail
import com.example.resepin.repository.MealRepository
import com.example.resepin.util.Resource
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: MealRepository) : ViewModel() {

    private val _random  = MutableLiveData<Resource<MealDetail>>()
    private val _popular = MutableLiveData<Resource<List<Meal>>>()

    val random:  LiveData<Resource<MealDetail>>  = _random
    val popular: LiveData<Resource<List<Meal>>>  = _popular

    // Resep admin dari Firebase — realtime Flow
    val resepAdmin = FirebaseManager.getResepFlow().asLiveData()

    init {
        loadRandom()
        loadPopular()
    }

    fun loadRandom() {
        viewModelScope.launch {
            _random.value = Resource.Loading
            _random.value = repo.getRandomMeal()
        }
    }

    fun loadPopular() {
        viewModelScope.launch {
            _popular.value = Resource.Loading
            _popular.value = repo.filterByCategory("Chicken")
        }
    }
}