package com.example.pashuaahar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class BreedGuideActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_breed_guide)

        findViewById<android.view.View>(R.id.backBtn).setOnClickListener {
            finish()
        }
    }
}