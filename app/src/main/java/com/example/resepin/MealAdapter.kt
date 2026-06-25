package com.example.resepin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.resepin.databinding.ItemMealBinding
import com.example.resepin.model.Meal

class MealAdapter(
    private val onClick: (Meal) -> Unit
) : ListAdapter<Meal, MealAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMealBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))

    inner class VH(private val b: ItemMealBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(meal: Meal) {
            b.tvTitle.text    = meal.strMeal
            b.tvCategory.text = meal.strCategory ?: ""
            Glide.with(b.root).
                load(meal.strMealThumb).
                placeholder(R.drawable.placeholder_food).
                error(R.drawable.placeholder_food).
                centerCrop().
                into(b.ivThumb)
            b.root.setOnClickListener { onClick(meal) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Meal>() {
            override fun areItemsTheSame(a: Meal, b: Meal)    = a.idMeal == b.idMeal
            override fun areContentsTheSame(a: Meal, b: Meal) = a == b
        }
    }
}