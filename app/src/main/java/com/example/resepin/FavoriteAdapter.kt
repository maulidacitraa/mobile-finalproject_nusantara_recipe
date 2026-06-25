package com.example.resepin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.resepin.databinding.ItemFavoriteBinding
import com.example.resepin.local.FavoriteEntity

class FavoriteAdapter(
    private val onItemClick:   (FavoriteEntity) -> Unit,
    private val onDeleteClick: (FavoriteEntity) -> Unit
) : ListAdapter<FavoriteEntity, FavoriteAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemFavoriteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))

    inner class VH(private val b: ItemFavoriteBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(fav: FavoriteEntity) {
            b.tvTitle.text    = fav.strMeal
            b.tvCategory.text = fav.strCategory
            Glide.with(b.root)
                .load(fav.strMealThumb)
                .placeholder(R.drawable.placeholder_food)
                .centerCrop()
                .into(b.ivThumb)
            b.root.setOnClickListener     { onItemClick(fav)   }
            b.btnDelete.setOnClickListener { onDeleteClick(fav) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<FavoriteEntity>() {
            override fun areItemsTheSame(a: FavoriteEntity, b: FavoriteEntity) = a.idMeal == b.idMeal
            override fun areContentsTheSame(a: FavoriteEntity, b: FavoriteEntity) = a == b
        }
    }
}