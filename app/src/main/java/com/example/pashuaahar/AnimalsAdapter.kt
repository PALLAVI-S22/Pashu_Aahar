package com.example.pashuaahar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class AnimalsAdapter(private val animals: List<Animal>) :
    RecyclerView.Adapter<AnimalsAdapter.AnimalViewHolder>() {

    class AnimalViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.animalIcon)
        val type: TextView = view.findViewById(R.id.animalTypeTxt)
        val breed: TextView = view.findViewById(R.id.breedTxt)
        val milk: TextView = view.findViewById(R.id.milkYieldTxt)
        val date: TextView = view.findViewById(R.id.dateTxt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_animal, parent, false)
        return AnimalViewHolder(view)
    }

    override fun onBindViewHolder(holder: AnimalViewHolder, position: Int) {
        val animal = animals[position]
        val context = holder.itemView.context
        holder.type.text = animal.animal
        holder.breed.text = context.getString(R.string.breed_placeholder, animal.breed)
        holder.milk.text = context.getString(R.string.milk_yield_placeholder, animal.milkYield)

        val imageRes = when (animal.animal.lowercase()) {
            "cow" -> R.drawable.cow
            "buffalo" -> R.drawable.buffalo
            "goat" -> R.drawable.goat
            "sheep" -> R.drawable.sheep
            else -> R.drawable.cow
        }
        holder.icon.setImageResource(imageRes)

        animal.timestamp?.let {
            val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
            holder.date.text = sdf.format(it.toDate())
        }
    }

    override fun getItemCount() = animals.size
}
