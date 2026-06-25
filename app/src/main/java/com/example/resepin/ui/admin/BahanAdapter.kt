package com.example.resepin.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.resepin.databinding.ItemBahanBinding

class BahanAdapter(private val list: List<String>) :
    RecyclerView.Adapter<BahanAdapter.VH>() {

    inner class VH(val b: ItemBahanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemBahanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.b.tvBahan.text = list[position]
        holder.b.tvNomor.text = "${position + 1}"
    }
}
