package com.example.projectpulih

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.projectpulih.JurnalOnline.JurnalOnlineFormActivity
import com.example.projectpulih.PanduanOnline.PanduanOnlineActivity
import com.example.projectpulih.data.api.RetrofitClient
import com.example.projectpulih.databinding.ActivityJournalBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

/**
 * Layar Riwayat Jurnal (Penerapan TabLayout, ViewPager2, TabLayoutMediator, & RecyclerView - Pertemuan 10)
 * Terhubung ke Supabase REST API (Pertemuan 13)
 */
class JournalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJournalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityJournalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.journalRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupTabsAndViewPager()
        setupBottomNav()
        setupActions()
    }

    override fun onResume() {
        super.onResume()
        loadSummaryFromSupabase()
    }

    private fun setupTabsAndViewPager() {
        val tabsAdapter = JournalTabsAdapter(this)
        binding.viewPagerJournal.adapter = tabsAdapter

        TabLayoutMediator(binding.tabLayoutJournal, binding.viewPagerJournal) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Semua"
                    val badge = tab.getOrCreateBadge()
                    badge.isVisible = true
                    badge.number = 0
                    badge.backgroundColor = ContextCompat.getColor(this, R.color.forest_sage)
                }
                1 -> tab.text = "Minggu Ini"
                2 -> tab.text = "Bulan Ini"
            }
        }.attach()
    }

    fun loadSummaryFromSupabase() {
        lifecycleScope.launch {
            try {
                val list = RetrofitClient.service.getJurnal(RetrofitClient.API_KEY)
                binding.tvStatTotal.text = list.size.toString()

                val dominantMood = list
                    .groupingBy { it.mood }
                    .eachCount()
                    .maxByOrNull { it.value }
                    ?.key ?: "Tenang"
                binding.tvStatMood.text = dominantMood

                val firstTab = binding.tabLayoutJournal.getTabAt(0)
                firstTab?.getOrCreateBadge()?.apply {
                    isVisible = true
                    number = list.size
                }
            } catch (_: Exception) {
                // Biarkan nilai terakhir jika offline
            }
        }
    }

    private fun setupActions() {
        binding.btnNotification.setOnClickListener {
            Toast.makeText(this, "Tidak ada notifikasi baru.", Toast.LENGTH_SHORT).show()
        }

        binding.btnFilterJournal.setOnClickListener {
            Toast.makeText(this, "Menampilkan jurnal tersinkronisasi Supabase.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBottomNav() {
        binding.btnNavBeranda.setOnClickListener {
            finish()
        }

        binding.btnNavJurnal.setOnClickListener {
            // Sudah di halaman Jurnal
        }

        binding.btnNavTambah.setOnClickListener {
            startActivity(Intent(this, JurnalOnlineFormActivity::class.java))
        }

        binding.btnNavPanduan.setOnClickListener {
            startActivity(Intent(this, PanduanOnlineActivity::class.java))
            finish()
        }
    }
}
