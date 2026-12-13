package com.example.projectpulih.JurnalOnline

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projectpulih.data.model.Jurnal
import com.example.projectpulih.databinding.ItemJurnalOnlineBinding

class JurnalOnlineAdapter(
    private val onEdit: (Jurnal) -> Unit,
    private val onDelete: (Jurnal) -> Unit
) : RecyclerView.Adapter<JurnalOnlineAdapter.JurnalViewHolder>() {

    private val items = mutableListOf<Jurnal>()

    class JurnalViewHolder(val binding: ItemJurnalOnlineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): JurnalViewHolder {
        val binding = ItemJurnalOnlineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return JurnalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JurnalViewHolder, position: Int) {
        val jurnal = items[position]
        holder.binding.tvJudul.text = jurnal.judul
        holder.binding.tvMeta.text = "Mood: ${jurnal.mood} • Kategori: ${jurnal.kategori}"
        holder.binding.tvIsi.text = jurnal.isi
        holder.binding.btnEdit.setOnClickListener { onEdit(jurnal) }
        holder.binding.btnDelete.setOnClickListener { onDelete(jurnal) }
    }

    override fun getItemCount(): Int = items.size

    fun updateJurnal(newJurnal: List<Jurnal>) {
        items.clear()
        items.addAll(newJurnal)
        notifyDataSetChanged()
    }
}
