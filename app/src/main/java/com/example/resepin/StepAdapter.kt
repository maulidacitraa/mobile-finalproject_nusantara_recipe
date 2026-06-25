package com.example.resepin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.resepin.databinding.ItemStepBinding

class StepAdapter(
    private val steps: List<String>
) : RecyclerView.Adapter<StepAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemStepBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = steps.size

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(steps[position], position + 1)

    class VH(private val b: ItemStepBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(step: String, number: Int) {
            b.tvNumber.text = number.toString()
            b.tvStep.text   = step
        }
    }
}