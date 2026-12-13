package com.example.projectpulih.PanduanOnline

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectpulih.JournalActivity
import com.example.projectpulih.JurnalOnline.JurnalOnlineFormActivity
import com.example.projectpulih.data.api.RetrofitClient
import com.example.projectpulih.data.model.Panduan
import com.example.projectpulih.databinding.FragmentPanduanOnlineBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class PanduanOnlineFragment : Fragment() {
    private var _binding: FragmentPanduanOnlineBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PanduanOnlineAdapter
    private var allPanduan: List<Panduan> = emptyList()
    private var isBookmarked = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanOnlineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PanduanOnlineAdapter(
            onEdit = { panduan -> openForm(panduan) },
            onDelete = { panduan -> confirmDelete(panduan) }
        )
        binding.rvPanduan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPanduan.adapter = adapter
        binding.fabAddPanduan.setOnClickListener { openForm() }

        setupAfirmasiActions()
        setupCategoryFilter()
        setupBottomNav()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadPanduan()
    }

    private fun setupAfirmasiActions() {
        binding.btnBookmark.setOnClickListener {
            isBookmarked = !isBookmarked
            Toast.makeText(
                requireContext(),
                if (isBookmarked) "Afirmasi disimpan ke favorit" else "Dihapus dari favorit",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnShareAfirmasi.setOnClickListener {
            val quote = binding.tvAfirmasiQuote.text.toString()
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "$quote\n— Pulih Sejenak")
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Afirmasi"))
        }

        binding.btnTarikNapas.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("🌬️ Latihan Napas 4-7-8")
                .setMessage(
                    "1. Tarik napas perlahan melalui hidung (4 detik)\n" +
                    "2. Tahan napas dengan nyaman (7 detik)\n" +
                    "3. Hembuskan perlahan melalui mulut (8 detik)"
                )
                .setPositiveButton("Selesai", null)
                .show()
        }

        binding.btnNotification.setOnClickListener {
            Toast.makeText(requireContext(), "Tidak ada notifikasi baru.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupCategoryFilter() {
        binding.chipGroupPanduan.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(selectedId) ?: return@setOnCheckedStateChangeListener
            applyFilter(chip.text.toString())
        }
    }

    private fun applyFilter(category: String) {
        val filtered = if (category.equals("Semua", ignoreCase = true)) {
            allPanduan
        } else {
            allPanduan.filter { it.kategori.contains(category, ignoreCase = true) }
        }
        adapter.updatePanduan(filtered)
        binding.tvEmpty.isVisible = filtered.isEmpty()
        binding.tvKoleksiCount.text = "${filtered.size} Koleksi"
    }

    private fun setupBottomNav() {
        binding.btnNavBeranda.setOnClickListener {
            activity?.finish()
        }
        binding.btnNavJurnal.setOnClickListener {
            startActivity(Intent(requireContext(), JournalActivity::class.java))
            activity?.finish()
        }
        binding.btnNavTambah.setOnClickListener {
            startActivity(Intent(requireContext(), JurnalOnlineFormActivity::class.java))
        }
        binding.btnNavPanduan.setOnClickListener {
            // Sudah di halaman Panduan
        }
    }

    private fun openForm(panduan: Panduan? = null) {
        val intent = Intent(requireContext(), PanduanOnlineFormActivity::class.java)
        if (panduan != null) {
            intent.putExtra("id", panduan.id)
            intent.putExtra("judul", panduan.judul)
            intent.putExtra("deskripsi", panduan.deskripsi)
            intent.putExtra("kategori", panduan.kategori)
            intent.putExtra("durasi_baca", panduan.durasiBaca)
        }
        startActivity(intent)
    }

    private fun loadPanduan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allPanduan = RetrofitClient.service.getPanduan(
                    RetrofitClient.API_KEY
                )
                if (_binding == null) return@launch
                val checkedId = binding.chipGroupPanduan.checkedChipId
                val activeCategory = binding.chipGroupPanduan.findViewById<Chip>(checkedId)?.text?.toString() ?: "Semua"
                applyFilter(activeCategory)
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat daftar panduan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun confirmDelete(panduan: Panduan) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus panduan")
            .setMessage("Hapus panduan '${panduan.judul}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deletePanduan(
                            RetrofitClient.API_KEY, "eq.${panduan.id}"
                        )
                        if (response.isSuccessful) loadPanduan()
                        else Toast.makeText(
                            requireContext(),
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            requireContext(),
                            "Koneksi gagal", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }.show()
    }

    override fun onDestroyView() {
        binding.rvPanduan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
