package com.example.projectpulih.PanduanOnline

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projectpulih.R
import com.example.projectpulih.data.model.Panduan
import com.example.projectpulih.databinding.ItemPanduanOnlineBinding

class PanduanOnlineAdapter(
    private val onEdit: (Panduan) -> Unit,
    private val onDelete: (Panduan) -> Unit
) : RecyclerView.Adapter<PanduanOnlineAdapter.PanduanViewHolder>() {

    private val items = mutableListOf<Panduan>()

    class PanduanViewHolder(val binding: ItemPanduanOnlineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): PanduanViewHolder {
        val binding = ItemPanduanOnlineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PanduanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanduanViewHolder, position: Int) {
        val panduan = items[position]
        holder.binding.tvJudul.text = panduan.judul
        holder.binding.tvDeskripsi.text = panduan.deskripsi
        holder.binding.tvMeta.text = "Baca ${panduan.durasiBaca} • ${panduan.kategori}"

        val iconRes = when {
            panduan.kategori.contains("pernapasan", ignoreCase = true) -> R.drawable.ic_breath
            panduan.kategori.contains("tidur", ignoreCase = true) -> R.drawable.ic_meditation
            else -> R.drawable.ic_leaf
        }
        holder.binding.ivKategoriIcon.setImageResource(iconRes)

        holder.binding.btnEdit.setOnClickListener { onEdit(panduan) }
        holder.binding.btnDelete.setOnClickListener { onDelete(panduan) }
    }

    override fun getItemCount(): Int = items.size

    fun updatePanduan(newPanduan: List<Panduan>) {
        items.clear()
        items.addAll(newPanduan)
        notifyDataSetChanged()
    }
}
