package com.example.pashuaahar

import com.google.firebase.Timestamp

data class Animal(
    val id: String = "",
    val userId: String = "",
    val animal: String = "",
    val breed: String = "",
    val age: String = "",
    val weight: String = "",
    val milkYield: String = "",
    val timestamp: Timestamp? = null
)
