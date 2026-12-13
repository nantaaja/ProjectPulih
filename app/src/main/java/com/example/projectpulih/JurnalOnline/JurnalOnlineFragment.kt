package com.example.projectpulih.JurnalOnline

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
import com.example.projectpulih.R
import com.example.projectpulih.data.api.RetrofitClient
import com.example.projectpulih.data.model.Jurnal
import com.example.projectpulih.databinding.FragmentJurnalOnlineBinding
import kotlinx.coroutines.launch

class JurnalOnlineFragment : Fragment() {
    private var _binding: FragmentJurnalOnlineBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: JurnalOnlineAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJurnalOnlineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.title = "Jurnal Online"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener {
            activity?.finish()
        }

        adapter = JurnalOnlineAdapter(
            onEdit = { jurnal -> openForm(jurnal) },
            onDelete = { jurnal -> confirmDelete(jurnal) }
        )
        binding.rvJurnal.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJurnal.adapter = adapter
        binding.fabAddJurnal.setOnClickListener { openForm() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadJurnal()
    }

    private fun openForm(jurnal: Jurnal? = null) {
        val intent = Intent(requireContext(), JurnalOnlineFormActivity::class.java)
        if (jurnal != null) {
            intent.putExtra("id", jurnal.id)
            intent.putExtra("judul", jurnal.judul)
            intent.putExtra("isi", jurnal.isi)
            intent.putExtra("mood", jurnal.mood)
            intent.putExtra("kategori", jurnal.kategori)
        }
        startActivity(intent)
    }

    private fun loadJurnal() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val jurnalList = RetrofitClient.service.getJurnal(
                    RetrofitClient.API_KEY
                )
                if (_binding == null) return@launch
                adapter.updateJurnal(jurnalList)
                binding.tvEmpty.isVisible = jurnalList.isEmpty()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat daftar jurnal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun confirmDelete(jurnal: Jurnal) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus jurnal")
            .setMessage("Hapus jurnal '${jurnal.judul}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteJurnal(
                            RetrofitClient.API_KEY, "eq.${jurnal.id}"
                        )
                        if (response.isSuccessful) loadJurnal()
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
        binding.rvJurnal.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
