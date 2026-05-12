package com.example.pashuaahar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AnalysisActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_analysis)

        findViewById<View>(R.id.backBtn).setOnClickListener {
            finish()
        }

        val chart = findViewById<LineChart>(R.id.lineChart)
        setupChart(chart)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_analysis
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_calculator -> {
                    startActivity(Intent(this, InputActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_analysis -> true
                R.id.nav_tips -> {
                    startActivity(Intent(this, TipsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupChart(chart: LineChart) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            chart.setNoDataText(getString(R.string.please_login_first))
            chart.setNoDataTextColor(resources.getColor(R.color.text_main, theme))
            return
        }

        chart.setNoDataTextColor(resources.getColor(R.color.text_main, theme))
        chart.xAxis.textColor = resources.getColor(R.color.text_main, theme)
        chart.axisLeft.textColor = resources.getColor(R.color.text_main, theme)
        chart.axisRight.isEnabled = false
        chart.legend.textColor = resources.getColor(R.color.text_main, theme)
        chart.description.isEnabled = false

        FirebaseFirestore.getInstance().collection("LivestockData")
            .whereEqualTo("userId", user.uid)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    chart.setNoDataText(getString(R.string.no_data_chart))
                    chart.invalidate()
                    return@addOnSuccessListener
                }

                val entries = mutableListOf<Entry>()
                var index = 0f
                for (doc in documents) {
                    val yield = doc.getString("milkYield")?.toFloatOrNull() ?: 0f
                    entries.add(Entry(index++, yield))
                }

                val dataSet = LineDataSet(entries, getString(R.string.milk_yield_litres))
                dataSet.color = resources.getColor(R.color.primary_green, theme)
                dataSet.setCircleColor(resources.getColor(R.color.primary_green, theme))
                dataSet.lineWidth = 3f
                dataSet.circleRadius = 5f
                dataSet.setDrawCircleHole(false)
                dataSet.valueTextSize = 12f
                dataSet.valueTextColor = resources.getColor(R.color.text_main, theme)
                
                chart.data = LineData(dataSet)
                chart.animateX(1000)
                chart.invalidate()
            }
            .addOnFailureListener { e ->
                val errorMessage = getString(R.string.error_fetching_data, e.message)
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                chart.setNoDataText(errorMessage)
                chart.invalidate()
            }
    }
}
