package com.example.pashuaahar

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_main)

        // Setup Card Listeners
        findViewById<View>(R.id.calculatorCard).setOnClickListener {
            startActivity(Intent(this, InputActivity::class.java))
        }

        findViewById<View>(R.id.analysisCard).setOnClickListener {
            startActivity(Intent(this, AnalysisActivity::class.java))
        }

        findViewById<View>(R.id.tipsCard).setOnClickListener {
            startActivity(Intent(this, TipsActivity::class.java))
        }

        findViewById<View>(R.id.guideCard).setOnClickListener {
            startActivity(Intent(this, BreedGuideActivity::class.java))
        }

        // Setup Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_calculator -> {
                    startActivity(Intent(this, InputActivity::class.java))
                    true
                }
                R.id.nav_analysis -> {
                    startActivity(Intent(this, AnalysisActivity::class.java))
                    true
                }
                R.id.nav_tips -> {
                    startActivity(Intent(this, TipsActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
}
