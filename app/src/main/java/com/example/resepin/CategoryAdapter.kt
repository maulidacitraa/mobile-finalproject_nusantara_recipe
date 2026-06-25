package com.example.resepin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.resepin.databinding.ItemCategoryBinding
import com.example.resepin.model.MealCategory

class CategoryAdapter(
    private val onClick: (MealCategory) -> Unit
) : ListAdapter<MealCategory, CategoryAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))

    inner class VH(private val b: ItemCategoryBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(cat: MealCategory) {
            b.tvCategory.text = cat.strCategory
            Glide.with(b.root)
                .load(cat.strCategoryThumb)
                .placeholder(R.drawable.placeholder_food)
                .centerCrop()
                .into(b.ivCategory)
            b.root.setOnClickListener { onClick(cat) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MealCategory>() {
            override fun areItemsTheSame(a: MealCategory, b: MealCategory) = a.idCategory == b.idCategory
            override fun areContentsTheSame(a: MealCategory, b: MealCategory) = a == b
        }
    }
}