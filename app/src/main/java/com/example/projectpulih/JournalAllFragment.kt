package com.example.projectpulih

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectpulih.JurnalOnline.JurnalOnlineFormActivity
import com.example.projectpulih.data.api.RetrofitClient
import com.example.projectpulih.data.model.Jurnal
import com.example.projectpulih.databinding.FragmentJournalListBinding
import kotlinx.coroutines.launch

/**
 * Tab 1: Menampilkan Semua Riwayat Jurnal dari Supabase dengan RecyclerView
 */
class JournalAllFragment : Fragment() {

    private var _binding: FragmentJournalListBinding? = null
    private val binding get() = _binding!!
    private lateinit var journalAdapter: JournalAdapter
    private val rawJurnals = mutableListOf<Jurnal>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJournalListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        journalAdapter = JournalAdapter(mutableListOf()) { selectedItem ->
            val target = rawJurnals.find { it.id.toInt() == selectedItem.id }
            if (target != null) {
                showOptionsDialog(target)
            }
        }

        binding.rvJournalList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = journalAdapter
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadJurnal()
    }

    private fun loadJurnal() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = RetrofitClient.service.getJurnal(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                rawJurnals.clear()
                rawJurnals.addAll(list)
                journalAdapter.updateData(list.map { mapToModel(it) })
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat jurnal dari Supabase", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showOptionsDialog(jurnal: Jurnal) {
        AlertDialog.Builder(requireContext())
            .setTitle(jurnal.judul)
            .setItems(arrayOf("Edit Catatan", "Hapus Catatan")) { _, which ->
                when (which) {
                    0 -> {
                        val intent = Intent(requireContext(), JurnalOnlineFormActivity::class.java).apply {
                            putExtra("id", jurnal.id)
                            putExtra("judul", jurnal.judul)
                            putExtra("isi", jurnal.isi)
                            putExtra("mood", jurnal.mood)
                            putExtra("kategori", jurnal.kategori)
                        }
                        startActivity(intent)
                    }
                    1 -> confirmDelete(jurnal)
                }
            }
            .show()
    }

    private fun confirmDelete(jurnal: Jurnal) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus jurnal")
            .setMessage("Yakin ingin menghapus '${jurnal.judul}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteJurnal(
                            RetrofitClient.API_KEY, "eq.${jurnal.id}"
                        )
                        if (response.isSuccessful) {
                            loadJurnal()
                            (activity as? JournalActivity)?.loadSummaryFromSupabase()
                        } else {
                            Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    private fun mapToModel(j: Jurnal): JournalModel {
        val (emoji, type) = when {
            j.mood.contains("gembira", true) || j.mood.contains("sangat", true) -> "🤩" to "sangat_baik"
            j.mood.contains("netral", true) || j.mood.contains("biasa", true) -> "😐" to "biasa_saja"
            j.mood.contains("gelisah", true) || j.mood.contains("sedih", true) || j.mood.contains("lelah", true) -> "😔" to "lelah"
            else -> "😊" to "tenang"
        }
        val dateText = j.createdAt?.take(10) ?: "Hari ini"
        val tags = j.kategori.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return JournalModel(
            id = j.id.toInt(),
            moodEmoji = emoji,
            moodName = j.mood,
            moodType = type,
            date = "${j.judul} • $dateText",
            content = j.isi,
            tags = tags
        )
    }

    override fun onDestroyView() {
        binding.rvJournalList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
