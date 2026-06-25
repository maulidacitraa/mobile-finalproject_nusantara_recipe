package com.example.resepin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.resepin.databinding.ItemIngredientBinding
import com.example.resepin.model.IngredientItem

class IngredientAdapter(
    private val items: List<IngredientItem>
) : RecyclerView.Adapter<IngredientAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemIngredientBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(items[position])

    class VH(private val b: ItemIngredientBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: IngredientItem) {
            b.tvIngredient.text = item.name
            b.tvMeasure.text    = item.measure
        }
    }
}