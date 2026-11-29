package com.vishalsharma.whatwewear.utils

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

// The last searches, saved on the phone for the signed-in user
class RecentSearches(context: Context) {
    private val prefs = context.getSharedPreferences("recent_searches", Context.MODE_PRIVATE)
    private val key = "items_" + (FirebaseAuth.getInstance().currentUser?.uid ?: "guest")

    fun load(): List<String> =
        prefs.getString(key, "").orEmpty().split("\n").filter { it.isNotBlank() }

    fun add(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        save(listOf(clean) + load().filterNot { it.equals(clean, ignoreCase = true) })
    }

    fun remove(query: String) {
        save(load().filterNot { it.equals(query, ignoreCase = true) })
    }

    private fun save(list: List<String>) {
        prefs.edit().putString(key, list.take(8).joinToString("\n")).apply()
    }
}