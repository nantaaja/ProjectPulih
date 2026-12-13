package com.example.projectpulih.PanduanOnline

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projectpulih.R
import com.example.projectpulih.data.api.RetrofitClient
import com.example.projectpulih.databinding.ActivityPanduanOnlineFormBinding
import kotlinx.coroutines.launch

class PanduanOnlineFormActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPanduanOnlineFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isEdit = intent.hasExtra("id")
        val panduanId = intent.getLongExtra("id", 0)

        binding.toolbar.title = if (isEdit) "Edit Panduan" else "Tambah Panduan"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSavePanduan.text = if (isEdit) "Update" else "Simpan"

        if (isEdit) {
            binding.etJudul.setText(intent.getStringExtra("judul"))
            binding.etDeskripsi.setText(intent.getStringExtra("deskripsi"))
            binding.etKategori.setText(intent.getStringExtra("kategori"))
            binding.etDurasiBaca.setText(intent.getStringExtra("durasi_baca"))
        }

        binding.btnSavePanduan.setOnClickListener {
            val judul = binding.etJudul.text.toString().trim()
            val deskripsi = binding.etDeskripsi.text.toString().trim()
            val kategori = binding.etKategori.text.toString().trim()
            val durasiBaca = binding.etDurasiBaca.text.toString().trim()

            if (judul.isBlank() || deskripsi.isBlank() || kategori.isBlank() || durasiBaca.isBlank()) {
                Toast.makeText(
                    this, "Isi semua kolom", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "judul" to judul,
                "deskripsi" to deskripsi,
                "kategori" to kategori,
                "durasi_baca" to durasiBaca
            )
            binding.btnSavePanduan.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editPanduan(RetrofitClient.API_KEY, "eq.$panduanId", data)
                    } else {
                        api.addPanduan(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@PanduanOnlineFormActivity,
                            "Gagal: ${response.code()}", Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@PanduanOnlineFormActivity,
                        "Koneksi gagal", Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSavePanduan.isEnabled = true
            }
        }
    }
}
