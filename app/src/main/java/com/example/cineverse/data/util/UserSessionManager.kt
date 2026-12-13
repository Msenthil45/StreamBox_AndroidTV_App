package com.example.cineverse.data.util

import android.content.Context
import android.content.SharedPreferences

class UserSessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("cineverse_session", Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var username: String
        get() = prefs.getString("username", "Prime User") ?: "Prime User"
        set(value) = prefs.edit().putString("username", value).apply()

    var userPhone: String
        get() = prefs.getString("user_phone", "") ?: ""
        set(value) = prefs.edit().putString("user_phone", value).apply()

    var preferredLanguage: String
        get() = prefs.getString("preferred_language", "en") ?: "en"
        set(value) = prefs.edit().putString("preferred_language", value).apply()

    var preferredLanguageName: String
        get() = prefs.getString("preferred_language_name", "English") ?: "English"
        set(value) = prefs.edit().putString("preferred_language_name", value).apply()

    fun logout() {
        prefs.edit().clear().apply()
    }
}
