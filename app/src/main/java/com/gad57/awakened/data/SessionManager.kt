package com.gad57.awakened.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
    private val KEY_SESSION_ID = "session_id"
    private val KEY_HISTORY = "history"

    // ===== Сессия =====
    fun saveSessionId(sessionId: String) {
        prefs.edit().putString(KEY_SESSION_ID, sessionId).apply()
    }

    fun getSessionId(): String? {
        return prefs.getString(KEY_SESSION_ID, null)
    }

    fun hasSession(): Boolean {
        return getSessionId() != null
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_SESSION_ID)
            .remove(KEY_HISTORY)
            .apply()
    }

    // ===== История =====
    fun saveHistory(history: List<String>) {
        val historyString = history.joinToString(";;;")
        prefs.edit().putString(KEY_HISTORY, historyString).apply()
    }

    fun getHistory(): List<String> {
        val historyString = prefs.getString(KEY_HISTORY, "") ?: ""
        return if (historyString.isNotEmpty()) {
            historyString.split(";;;")
        } else {
            emptyList()
        }
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }
}