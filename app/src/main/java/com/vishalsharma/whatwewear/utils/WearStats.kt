package com.vishalsharma.whatwewear.utils

import com.vishalsharma.whatwewear.domain.model.ClothingItem

const val NOT_WORN_DAYS = 30
private const val DAY_MS = 24L * 60 * 60 * 1000

fun ClothingItem.isNotWornLately(now: Long = System.currentTimeMillis()): Boolean {
    val reference = if (lastWornAt > 0) lastWornAt else createdAt
    return reference > 0 && (now - reference) / DAY_MS >= NOT_WORN_DAYS
}

fun ClothingItem.wornLabel(): String = when (wearCount) {
    0 -> "not worn yet"
    1 -> "worn once"
    else -> "worn $wearCount times"
}

// "T-shirt · Black". Falls back to the category for older items without a type.
fun ClothingItem.typeAndColor(): String =
    listOf(type, color).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { category }