package com.example.onlinecoursesclient.feature_courses.data

import android.content.Context

class SearchHistoryRepository(
    context: Context
) {
    private val prefs = context.getSharedPreferences(
        "search_history_prefs",
        Context.MODE_PRIVATE
    )

    fun getHistory(): List<String> {
        return prefs.getStringSet(KEY_HISTORY, emptySet())
            ?.toList()
            ?.sortedByDescending { prefs.getLong("${KEY_TIME}_$it", 0L) }
            ?: emptyList()
    }

    fun addToHistory(query: String) {
        val trimmedQuery = query.trim()

        if (trimmedQuery.isBlank()) return

        val currentHistory = getHistory()
            .filter { it != trimmedQuery }
            .toMutableList()

        currentHistory.add(0, trimmedQuery)

        val limitedHistory = currentHistory.take(10)

        prefs.edit()
            .putStringSet(KEY_HISTORY, limitedHistory.toSet())
            .putLong("${KEY_TIME}_$trimmedQuery", System.currentTimeMillis())
            .apply()
    }

    fun clearHistory() {
        val editor = prefs.edit()

        getHistory().forEach { query ->
            editor.remove("${KEY_TIME}_$query")
        }

        editor.remove(KEY_HISTORY)
        editor.apply()
    }

    private companion object {
        const val KEY_HISTORY = "search_history"
        const val KEY_TIME = "search_history_time"
    }
}