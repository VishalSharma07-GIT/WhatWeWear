package com.vishalsharma.whatwewear.utils

object ClothingTypes {
    val byCategory: Map<String, List<String>> = linkedMapOf(
        "Tops" to listOf("T-shirt", "Shirt", "Polo", "Sweater", "Hoodie", "Kurta", "Blouse", "Tank top"),
        "Bottoms" to listOf("Jeans", "Trousers", "Chinos", "Shorts", "Skirt", "Joggers", "Leggings"),
        "Dresses" to listOf("Dress", "Jumpsuit"),
        "Outerwear" to listOf("Jacket", "Coat", "Blazer", "Cardigan"),
        "Shoes" to listOf("Sneakers", "Loafers", "Boots", "Sandals", "Formal shoes", "Heels"),
        "Accessories" to listOf("Watch", "Belt", "Bag", "Cap", "Sunglasses", "Scarf", "Jewellery")
    )

    private val aliases = mapOf(
        "tee" to "T-shirt", "tshirt" to "T-shirt", "t shirt" to "T-shirt",
        "trouser" to "Trousers", "pants" to "Trousers", "jean" to "Jeans",
        "sneaker" to "Sneakers", "trainers" to "Sneakers",
        "boot" to "Boots", "sandal" to "Sandals", "loafer" to "Loafers",
        "sweatshirt" to "Hoodie"
    )

    // The listed type that matches this text, or null
    fun canonical(type: String): String? {
        val clean = type.trim().lowercase()
        if (clean.isEmpty()) return null
        aliases[clean]?.let { return it }
        return byCategory.values.flatten().firstOrNull { it.lowercase() == clean }
    }

    fun categoryOf(type: String): String? {
        val canonical = canonical(type) ?: return null
        return byCategory.entries.firstOrNull { canonical in it.value }?.key
    }
}