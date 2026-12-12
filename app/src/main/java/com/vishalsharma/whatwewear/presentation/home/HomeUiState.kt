package com.vishalsharma.whatwewear.presentation.home

import com.vishalsharma.whatwewear.domain.model.ClothingItem

enum class HomeMode { Loading, Empty, Building, Ready }

data class HomeUiState(
    val mode: HomeMode = HomeMode.Loading,
    val loadFailed: Boolean = false,
    val greeting: String = "",
    val dateLine: String = "",
    val itemCount: Int = 0,

    val needsMoreTitle: String = "",
    val hasTop: Boolean = false,
    val hasBottom: Boolean = false,
    val hasShoes: Boolean = false,
    val progressFilled: Int = 0,
    val progressTotal: Int = 3,

    val outfit: List<ClothingItem> = emptyList(),
    val outfitTitle: String = "",
    val outfitReason: String = "",
    val wornToday: Boolean = false,
    val statsLine: String = "",
    val notWorn: List<ClothingItem> = emptyList(),
    val recent: List<ClothingItem> = emptyList(),
    val allItems: List<ClothingItem> = emptyList()
)