package com.vishalsharma.whatwewear.utils

import com.vishalsharma.whatwewear.domain.model.ClothingItem

// An item can have several seasons. They are saved as one text, like "Spring,Summer".
object Seasons {
    val all = listOf("Spring", "Summer", "Autumn", "Winter")

    fun parse(value: String): Set<String> =
        value.split(",")
            .map { it.trim() }
            .mapNotNull { part -> all.firstOrNull { it.equals(part, ignoreCase = true) } }
            .toSet()

    fun join(selected: Set<String>): String =
        all.filter { season -> selected.any { it.equals(season, ignoreCase = true) } }
            .joinToString(",")

    fun pretty(value: String): String = parse(value).joinToString(", ")
}

fun ClothingItem.hasSeason(season: String): Boolean =
    Seasons.parse(this.season).any { it.equals(season, ignoreCase = true) }