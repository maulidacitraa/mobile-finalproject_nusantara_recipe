package com.example.resepin.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.resepin.databinding.ItemKomentarBinding
import com.example.resepin.firebase.KomentarItem
import com.example.resepin.util.gone
import com.example.resepin.util.visible
import java.text.SimpleDateFormat
import java.util.*

class KomentarAdapter(
    private val onEdit: (KomentarItem) -> Unit,
    private val onDelete: (KomentarItem) -> Unit
) : ListAdapter<KomentarItem, KomentarAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemKomentarBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: KomentarItem) {
            b.tvUserName.text = item.userName
            b.tvIsi.text      = item.isi
            b.tvTanggal.text  = formatTanggal(item.createdAt)

            // Tampilkan bintang rating
            b.ratingBar.rating = item.rating.toFloat()

            // Tombol edit/hapus hanya tampil kalau milik user sendiri
            if (item.isOwner) {
                b.layoutAction.visible()
                b.btnEdit.setOnClickListener   { onEdit(item) }
                b.btnDelete.setOnClickListener { onDelete(item) }
            } else {
                b.layoutAction.gone()
            }
        }

        private fun formatTanggal(ts: Long): String {
            if (ts == 0L) return ""
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id"))
            return sdf.format(Date(ts))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemKomentarBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<KomentarItem>() {
            override fun areItemsTheSame(a: KomentarItem, b: KomentarItem) = a.id == b.id
            override fun areContentsTheSame(a: KomentarItem, b: KomentarItem) = a == b
        }
    }
}
