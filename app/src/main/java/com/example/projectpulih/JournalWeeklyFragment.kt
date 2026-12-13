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
 * Tab 2: Menampilkan Riwayat Jurnal Minggu Ini dari Supabase
 */
class JournalWeeklyFragment : Fragment() {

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
                val intent = Intent(requireContext(), JurnalOnlineFormActivity::class.java).apply {
                    putExtra("id", target.id)
                    putExtra("judul", target.judul)
                    putExtra("isi", target.isi)
                    putExtra("mood", target.mood)
                    putExtra("kategori", target.kategori)
                }
                startActivity(intent)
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
                val list = RetrofitClient.service.getJurnal(RetrofitClient.API_KEY).take(7)
                if (_binding == null) return@launch
                rawJurnals.clear()
                rawJurnals.addAll(list)
                journalAdapter.updateData(list.map { j ->
                    val (emoji, type) = when {
                        j.mood.contains("gembira", true) || j.mood.contains("sangat", true) -> "🤩" to "sangat_baik"
                        j.mood.contains("netral", true) || j.mood.contains("biasa", true) -> "😐" to "biasa_saja"
                        j.mood.contains("gelisah", true) || j.mood.contains("sedih", true) || j.mood.contains("lelah", true) -> "😔" to "lelah"
                        else -> "😊" to "tenang"
                    }
                    JournalModel(
                        id = j.id.toInt(),
                        moodEmoji = emoji,
                        moodName = j.mood,
                        moodType = type,
                        date = "${j.judul} • ${j.createdAt?.take(10) ?: "Hari ini"}",
                        content = j.isi,
                        tags = j.kategori.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    )
                })
            } catch (_: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat data minggu ini", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.rvJournalList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
