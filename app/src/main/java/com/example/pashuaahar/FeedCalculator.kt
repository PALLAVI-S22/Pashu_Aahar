package com.example.pashuaahar

object FeedCalculator {

    data class Ingredient(
        val name: String,
        val quantity: Double,
        val unit: String,
        val cost: Double
    )

    data class FeedResult(
        val recipe: String,
        val ingredients: List<Ingredient>,
        val totalWeightKg: Double,
        val homemadeCost: Double,
        val marketCost: Double,
        val marketPricePerKg: Double,
        val energy: Int,
        val protein: Int,
        val fiber: Int,
        val minerals: Int
    )

    // Current market prices per kg (hypothetical default)
    private const val PRICE_MAIZE = 28.0
    private const val PRICE_FODDER = 12.0
    private const val PRICE_COTTONSEED = 45.0
    private const val PRICE_PROTEIN_MIX = 55.0
    private const val PRICE_DRY_FEED = 18.0
    private const val PRICE_GREEN_GRASS = 8.0
    private const val PRICE_MINERAL_MIX = 100.0
    
    // Average Market Price for ready-made feed per kg
    private const val MARKET_FEED_AVG_PRICE = 42.0

    fun generateFeed(
        animal: String, 
        milkYield: Int, 
        customMarketPrice: Double? = null,
        customHomePricePerKg: Double? = null
    ): FeedResult {
        val marketPricePerKg = customMarketPrice ?: if (animal == "Goat") 50.0 else MARKET_FEED_AVG_PRICE
        
        val result = when (animal) {
            "Cow" -> {
                when {
                    milkYield <= 5 -> {
                        val ingredients = listOf(
                            Ingredient("Maize", 2.0, "kg", 2.0 * PRICE_MAIZE),
                            Ingredient("Fodder", 1.0, "kg", 1.0 * PRICE_FODDER)
                        )
                        createResult("2kg Maize + 1kg Fodder", ingredients, 3.0, marketPricePerKg, 60, 15, 20, 5)
                    }
                    milkYield <= 10 -> {
                        val ingredients = listOf(
                            Ingredient("Maize", 3.0, "kg", 3.0 * PRICE_MAIZE),
                            Ingredient("Cottonseed", 2.0, "kg", 2.0 * PRICE_COTTONSEED)
                        )
                        createResult("3kg Maize + 2kg Cottonseed", ingredients, 5.0, marketPricePerKg, 65, 20, 10, 5)
                    }
                    else -> {
                        val ingredients = listOf(
                            Ingredient("Maize", 5.0, "kg", 5.0 * PRICE_MAIZE),
                            Ingredient("Protein Mix", 3.0, "kg", 3.0 * PRICE_PROTEIN_MIX)
                        )
                        createResult("5kg Maize + 3kg Protein Mix", ingredients, 8.0, marketPricePerKg, 70, 25, 5, 0)
                    }
                }
            }
            "Buffalo" -> {
                when {
                    milkYield <= 5 -> {
                        val ingredients = listOf(
                            Ingredient("Dry Feed", 3.0, "kg", 3.0 * PRICE_DRY_FEED),
                            Ingredient("Fodder", 2.0, "kg", 2.0 * PRICE_FODDER)
                        )
                        createResult("3kg Dry Feed + 2kg Fodder", ingredients, 5.0, marketPricePerKg, 55, 12, 25, 8)
                    }
                    milkYield <= 10 -> {
                        val ingredients = listOf(
                            Ingredient("Maize", 5.0, "kg", 5.0 * PRICE_MAIZE),
                            Ingredient("Cottonseed", 2.0, "kg", 2.0 * PRICE_COTTONSEED)
                        )
                        createResult("5kg Maize + 2kg Cottonseed", ingredients, 7.0, marketPricePerKg, 60, 18, 15, 7)
                    }
                    else -> {
                        val ingredients = listOf(
                            Ingredient("Maize", 7.0, "kg", 7.0 * PRICE_MAIZE),
                            Ingredient("Protein Mix", 3.0, "kg", 3.0 * PRICE_PROTEIN_MIX)
                        )
                        createResult("7kg Maize + 3kg Protein Mix", ingredients, 10.0, marketPricePerKg, 65, 22, 8, 5)
                    }
                }
            }
            "Goat" -> {
                val ingredients = listOf(
                    Ingredient("Green Grass", 1.0, "kg", 1.0 * PRICE_GREEN_GRASS),
                    Ingredient("Mineral Mix", 0.1, "kg", 0.1 * PRICE_MINERAL_MIX)
                )
                createResult("1kg Green Grass + 100g Mineral Mix", ingredients, 1.1, marketPricePerKg, 50, 15, 25, 10)
            }
            else -> {
                val ingredients = listOf(
                    Ingredient("Green Grass", 2.0, "kg", 2.0 * PRICE_GREEN_GRASS),
                    Ingredient("Fodder", 0.5, "kg", 0.5 * PRICE_FODDER)
                )
                createResult("2kg Green Grass + 0.5kg Fodder", ingredients, 2.5, marketPricePerKg, 50, 10, 30, 10)
            }
        }

        // Override homemade cost if user provided a specific price per kg
        return if (customHomePricePerKg != null) {
            result.copy(homemadeCost = result.totalWeightKg * customHomePricePerKg)
        } else {
            result
        }
    }

    private fun createResult(recipe: String, ingredients: List<Ingredient>, weight: Double, marketPricePerKg: Double, energy: Int, protein: Int, fiber: Int, minerals: Int): FeedResult {
        val homemadeCost = ingredients.sumOf { it.cost }
        return FeedResult(recipe, ingredients, weight, homemadeCost, weight * marketPricePerKg, marketPricePerKg, energy, protein, fiber, minerals)
    }
}
