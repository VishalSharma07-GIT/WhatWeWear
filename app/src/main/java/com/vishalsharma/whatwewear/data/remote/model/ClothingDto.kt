package com.vishalsharma.whatwewear.data.remote.model

data class ClothingDto(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val type: String = "",
    val color: String = "",
    val size: String = "",
    val imageUrl: String = "",
    val season: String = "",
    val occasion: String = "",
    val createdAt: Long = 0L,
    val wearCount: Int = 0,
    val lastWornAt: Long = 0L,
    val favorite: Boolean = false
)