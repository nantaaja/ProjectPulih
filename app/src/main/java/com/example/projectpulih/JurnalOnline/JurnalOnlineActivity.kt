package com.example.projectpulih.JurnalOnline

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projectpulih.R

class JurnalOnlineActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jurnal_online)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.containerJurnalOnline, JurnalOnlineFragment())
                .commit()
        }
    }
}
