package com.example.pashuaahar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class InputActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_input)

        findViewById<View>(R.id.backBtn).setOnClickListener {
            finish()
        }

        val animalSpinner = findViewById<Spinner>(R.id.animalSpinner)
        val breedSpinner = findViewById<Spinner>(R.id.breedSpinner)
        val animalImage = findViewById<ImageView>(R.id.animalImage)
        val ageEdit = findViewById<EditText>(R.id.ageEdit)
        val weightEdit = findViewById<EditText>(R.id.weightEdit)
        val milkEdit = findViewById<EditText>(R.id.milkEdit)
        val generateBtn = findViewById<Button>(R.id.generateBtn)
        val saveBtn = findViewById<Button>(R.id.saveBtn)

        val animalDisplayNames = arrayOf(
            getString(R.string.cow),
            getString(R.string.buffalo),
            getString(R.string.goat),
            getString(R.string.sheep)
        )
        
        val animalKeys = arrayOf("Cow", "Buffalo", "Goat", "Sheep")

        val breedsMap = mapOf(
            "Cow" to arrayOf("Gir", "Sahiwal", "Red Sindhi", "Jersey", "Holstein Friesian", "Tharparkar", "Other"),
            "Buffalo" to arrayOf("Murrah", "Surti", "Jaffrabadi", "Nili-Ravi", "Bhadawari", "Mehsana", "Other"),
            "Goat" to arrayOf("Boer", "Saanen", "Jamunapari", "Beetal", "Barbari", "Sirohi", "Other"),
            "Sheep" to arrayOf("Merino", "Nellore", "Deccani", "Mandya", "Marwari", "Gaddi", "Other")
        )

        val animalAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, animalDisplayNames)
        animalSpinner.adapter = animalAdapter

        animalSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedAnimal = animalKeys[position]
                
                // Update Image
                when (selectedAnimal) {
                    "Cow" -> animalImage.setImageResource(R.drawable.cow)
                    "Buffalo" -> animalImage.setImageResource(R.drawable.buffalo)
                    "Goat" -> animalImage.setImageResource(R.drawable.goat)
                    "Sheep" -> animalImage.setImageResource(R.drawable.sheep)
                }
                animalImage.clearColorFilter()

                // Update Breeds Spinner
                val breeds = breedsMap[selectedAnimal] ?: arrayOf("Other")
                val breedAdapter = ArrayAdapter(this@InputActivity, android.R.layout.simple_spinner_dropdown_item, breeds)
                breedSpinner.adapter = breedAdapter
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        generateBtn.setOnClickListener {
            val yieldStr = milkEdit.text.toString()
            if (yieldStr.isEmpty()) {
                Toast.makeText(this, getString(R.string.please_enter_milk_yield), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val animalKey = animalKeys[animalSpinner.selectedItemPosition]
            val yieldValue = try { yieldStr.toFloat().toInt() } catch (e: Exception) { 0 }
            
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("animal", animalKey)
            intent.putExtra("yield", yieldValue)
            startActivity(intent)
        }

        saveBtn.setOnClickListener {
            saveDataToFirebase(breedSpinner, ageEdit, weightEdit, milkEdit, animalSpinner)
        }

        // Setup Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_calculator
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_calculator -> true
                R.id.nav_analysis -> {
                    startActivity(Intent(this, AnalysisActivity::class.java))
                    finish()
                    true
                }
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

    private fun saveDataToFirebase(breedSpinner: Spinner, ageEdit: EditText, weightEdit: EditText, milkEdit: EditText, animalSpinner: Spinner) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, getString(R.string.please_login_first), Toast.LENGTH_SHORT).show()
            return
        }

        val animal = animalSpinner.selectedItem.toString()
        val breed = breedSpinner.selectedItem.toString()
        val age = ageEdit.text.toString().trim()
        val weight = weightEdit.text.toString().trim()
        val milk = milkEdit.text.toString().trim()

        if (milk.isEmpty()) {
            Toast.makeText(this, getString(R.string.fill_required_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val data = hashMapOf(
            "userId" to user.uid,
            "animal" to animal,
            "breed" to breed,
            "age" to age,
            "weight" to weight,
            "milkYield" to milk,
            "timestamp" to com.google.firebase.Timestamp.now()
        )

        FirebaseFirestore.getInstance().collection("LivestockData")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.data_saved_success), Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getString(R.string.error_saving, e.message), Toast.LENGTH_SHORT).show()
            }
    }
}
