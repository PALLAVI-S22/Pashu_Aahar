package com.example.pashuaahar

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_settings)

        findViewById<Button>(R.id.btnEnglish).setOnClickListener {
            LocaleHelper.setLocale(this, "en")
            restartApp()
        }

        findViewById<Button>(R.id.btnKannada).setOnClickListener {
            LocaleHelper.setLocale(this, "kn")
            restartApp()
        }

        val backBtn = findViewById<View>(R.id.backBtn)
        if (backBtn != null) {
            backBtn.setOnClickListener { finish() }
        }
    }

    private fun restartApp() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}