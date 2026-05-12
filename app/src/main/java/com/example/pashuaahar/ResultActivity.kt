package com.example.pashuaahar

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_result)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.generate_feed_recipe)

        findViewById<android.view.View>(R.id.backBtn).setOnClickListener {
            finish()
        }

        val resultText = findViewById<TextView>(R.id.resultText)
        
        val energyText = findViewById<TextView>(R.id.energyText)
        val energyProgress = findViewById<ProgressBar>(R.id.energyProgress)
        val proteinText = findViewById<TextView>(R.id.proteinText)
        val proteinProgress = findViewById<ProgressBar>(R.id.proteinProgress)
        val fiberText = findViewById<TextView>(R.id.fiberText)
        val fiberProgress = findViewById<ProgressBar>(R.id.fiberProgress)
        val mineralsText = findViewById<TextView>(R.id.mineralsText)
        val mineralsProgress = findViewById<ProgressBar>(R.id.mineralsProgress)

        val animal = intent.getStringExtra("animal") ?: "Cow"
        val yield = intent.getIntExtra("yield", 0)

        // Get recipe and weight from calculator
        val result = FeedCalculator.generateFeed(animal, yield)
        resultText.text = result.recipe

        // Update Cost Comparison UI
        val marketTotalText = findViewById<TextView>(R.id.marketTotalText)
        val homeTotalText = findViewById<TextView>(R.id.homeTotalText)
        val savingsText = findViewById<TextView>(R.id.savingsText)

        marketTotalText.text = getString(R.string.currency_format, result.marketCost)
        homeTotalText.text = getString(R.string.currency_format, result.homemadeCost)
        
        val savings = result.marketCost - result.homemadeCost
        if (savings > 0) {
            savingsText.text = getString(R.string.savings_label, savings)
            savingsText.visibility = View.VISIBLE
        } else {
            savingsText.visibility = View.GONE
        }

        // Detailed Cost Breakdown
        val container = findViewById<android.widget.LinearLayout>(R.id.ingredientsCostContainer)
        container.removeAllViews()
        for (ing in result.ingredients) {
            val tv = TextView(this)
            tv.text = getString(R.string.ingredient_item_format, ing.name, ing.quantity, ing.unit, ing.cost)
            tv.textSize = 18f
            tv.setPadding(0, 8, 0, 8)
            tv.setTextColor(resources.getColor(R.color.text_main, theme))
            container.addView(tv)
        }

        findViewById<Button>(R.id.saveBtn).setOnClickListener {
            saveResultToFirebase(animal, yield, result)
        }

        findViewById<Button>(R.id.shareBtn).setOnClickListener {
            shareRecipe(animal, yield, result)
        }

        // Update Nutrient Breakdown UI
        energyText.text = "${result.energy}%"
        energyProgress.progress = result.energy
        
        proteinText.text = "${result.protein}%"
        proteinProgress.progress = result.protein

        fiberText.text = "${result.fiber}%"
        fiberProgress.progress = result.fiber

        mineralsText.text = "${result.minerals}%"
        mineralsProgress.progress = result.minerals
    }

    private fun shareRecipe(animal: String, yield: Int, result: FeedCalculator.FeedResult) {
        val shareBody = """
            Pashu Aahar - Feed Recipe 🌾
            --------------------------
            Animal: $animal
            Milk Yield: $yield L/Day
            
            Recipe:
            ${result.recipe}
            
            Estimated Costs:
            Market Cost: ₹${"%.2f".format(result.marketCost)}
            Homemade Cost: ₹${"%.2f".format(result.homemadeCost)}
            Potential Savings: ₹${"%.2f".format(result.marketCost - result.homemadeCost)}
            
            Download Pashu Aahar for smarter livestock management!
        """.trimIndent()

        val intent = android.content.Intent(android.content.Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Livestock Feed Recipe")
        intent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody)
        startActivity(android.content.Intent.createChooser(intent, "Share via"))
    }

    private fun saveResultToFirebase(animal: String, yield: Int, result: FeedCalculator.FeedResult) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            android.widget.Toast.makeText(this, getString(R.string.please_login_first), android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val data = hashMapOf(
            "userId" to user.uid,
            "animal" to animal,
            "milkYield" to yield.toString(),
            "recipe" to result.recipe,
            "homemadeCost" to result.homemadeCost,
            "marketCost" to result.marketCost,
            "timestamp" to com.google.firebase.Timestamp.now()
        )

        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("LivestockData")
            .add(data)
            .addOnSuccessListener {
                android.widget.Toast.makeText(this, getString(R.string.data_saved_success), android.widget.Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                android.widget.Toast.makeText(this, getString(R.string.error_saving, e.message), android.widget.Toast.LENGTH_SHORT).show()
            }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
