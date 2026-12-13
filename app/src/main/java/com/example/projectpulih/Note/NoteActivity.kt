package com.example.projectpulih.Note

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projectpulih.R

class NoteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.containerNote, FragmentNote())
                .commit()
        }
    }
}
