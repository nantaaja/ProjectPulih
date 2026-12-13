package com.example.projectpulih.JurnalOnline

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.projectpulih.R
import com.example.projectpulih.data.api.RetrofitClient
import com.example.projectpulih.databinding.ActivityJurnalOnlineFormBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class JurnalOnlineFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJurnalOnlineFormBinding
    private var selectedMood: String = "Tenang"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityJurnalOnlineFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.formRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val isEdit = intent.hasExtra("id")
        val jurnalId = intent.getLongExtra("id", 0)

        binding.tvToolbarTitle.text = if (isEdit) "Edit Catatan" else "Tambah Catatan"
        binding.tvHeading.text = if (isEdit) "Edit Catatan Harian" else "Tambah Catatan Harian"
        binding.btnSaveJurnal.text = if (isEdit) "Update Catatan" else "Simpan Catatan"
        binding.btnBack.setOnClickListener { finish() }

        setupMoodSelector()
        setupCategoryChips()
        setupPromptsAndCounter()

        if (isEdit) {
            binding.etJudul.setText(intent.getStringExtra("judul"))
            binding.etIsi.setText(intent.getStringExtra("isi"))
            val moodExtra = intent.getStringExtra("mood") ?: "Tenang"
            selectMoodByName(moodExtra)

            val kategoriExtra = intent.getStringExtra("kategori") ?: ""
            preselectCategories(kategoriExtra)
        }

        binding.btnSaveJurnal.setOnClickListener {
            val judul = binding.etJudul.text.toString().trim()
            val isi = binding.etIsi.text.toString().trim()
            val mood = selectedMood
            val kategori = getSelectedCategories()

            if (judul.isBlank() || isi.isBlank() || kategori.isBlank()) {
                Toast.makeText(
                    this,
                    "Isi judul, pilih kategori, dan tulis refleksimu",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "judul" to judul,
                "isi" to isi,
                "mood" to mood,
                "kategori" to kategori
            )
            binding.btnSaveJurnal.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editJurnal(RetrofitClient.API_KEY, "eq.$jurnalId", data)
                    } else {
                        api.addJurnal(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@JurnalOnlineFormActivity,
                            if (isEdit) "Catatan diperbarui!" else "Catatan disimpan!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@JurnalOnlineFormActivity,
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@JurnalOnlineFormActivity,
                        "Koneksi gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSaveJurnal.isEnabled = true
            }
        }
    }

    private fun moodItems(): List<Pair<String, LinearLayout>> = listOf(
        "Gembira" to binding.moodGembira,
        "Tenang" to binding.moodTenang,
        "Netral" to binding.moodNetral,
        "Gelisah" to binding.moodGelisah,
        "Sedih" to binding.moodSedih
    )

    private fun setupMoodSelector() {
        moodItems().forEach { (name, layout) ->
            layout.setOnClickListener { selectMoodByName(name) }
        }
        selectMoodByName(selectedMood)
    }

    private fun selectMoodByName(name: String) {
        val matched = moodItems().find { it.first.equals(name, ignoreCase = true) }?.first ?: "Tenang"
        selectedMood = matched
        binding.tvSelectedMoodBadge.text = matched

        moodItems().forEach { (itemName, layout) ->
            val label = layout.getChildAt(1) as? TextView
            if (itemName == matched) {
                layout.setBackgroundResource(R.drawable.bg_mood_form_selected)
                label?.setTextColor(ContextCompat.getColor(this, R.color.pure_white))
            } else {
                layout.setBackgroundResource(R.drawable.bg_mood_unselected)
                label?.setTextColor(ContextCompat.getColor(this, R.color.dark_slate))
            }
        }
    }

    private fun setupCategoryChips() {
        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, checkedIds ->
            binding.tvKategoriCount.text = "${checkedIds.size} dipilih"
        }
        binding.tvKategoriCount.text = "${binding.chipGroupKategori.checkedChipIds.size} dipilih"
    }

    private fun preselectCategories(kategoriText: String) {
        val parts = kategoriText.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        for (i in 0 until binding.chipGroupKategori.childCount) {
            val chip = binding.chipGroupKategori.getChildAt(i) as? Chip ?: continue
            chip.isChecked = parts.contains(chip.text.toString().lowercase())
        }
        binding.tvKategoriCount.text = "${binding.chipGroupKategori.checkedChipIds.size} dipilih"
    }

    private fun getSelectedCategories(): String {
        val selected = mutableListOf<String>()
        for (i in 0 until binding.chipGroupKategori.childCount) {
            val chip = binding.chipGroupKategori.getChildAt(i) as? Chip ?: continue
            if (chip.isChecked) selected.add(chip.text.toString())
        }
        return selected.joinToString(", ")
    }

    private fun setupPromptsAndCounter() {
        binding.tvPrompt1.setOnClickListener {
            val current = binding.etIsi.text.toString()
            val prefix = if (current.isBlank()) "Aku bersyukur karena " else "$current\nAku bersyukur karena "
            binding.etIsi.setText(prefix)
            binding.etIsi.setSelection(binding.etIsi.text.length)
        }
        binding.tvPrompt2.setOnClickListener {
            val current = binding.etIsi.text.toString()
            val prefix = if (current.isBlank()) "Hari ini aku belajar " else "$current\nHari ini aku belajar "
            binding.etIsi.setText(prefix)
            binding.etIsi.setSelection(binding.etIsi.text.length)
        }

        binding.etIsi.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.tvCharCount.text = "${s?.length ?: 0} / 500 karakter"
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
