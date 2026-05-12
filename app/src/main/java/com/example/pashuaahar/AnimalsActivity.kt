package com.example.pashuaahar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AnimalsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AnimalsAdapter
    private val animalList = mutableListOf<Animal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper.loadLocale(this)
        setContentView(R.layout.activity_animals)

        // Back button implementation
        findViewById<View>(R.id.backBtn).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.addAnimalFab).setOnClickListener {
            startActivity(Intent(this, InputActivity::class.java))
        }

        recyclerView = findViewById(R.id.animalsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = AnimalsAdapter(animalList)
        recyclerView.adapter = adapter

        fetchAnimalsFromFirestore()

        // Setup Bottom Navigation to match the new 5-tab system
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_home // Selected Home as Animals is a sub-page of Dashboard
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

    private fun fetchAnimalsFromFirestore() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, getString(R.string.please_login_animals), Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseFirestore.getInstance().collection("LivestockData")
            .whereEqualTo("userId", user.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                animalList.clear()
                for (doc in documents) {
                    val animal = doc.toObject(Animal::class.java).copy(id = doc.id)
                    animalList.add(animal)
                }
                adapter.notifyDataSetChanged()
                
                if (animalList.isEmpty()) {
                    Toast.makeText(this, getString(R.string.no_animal_records), Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getString(R.string.error_fetching_data, e.message), Toast.LENGTH_SHORT).show()
            }
    }
}
