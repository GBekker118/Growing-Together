package com.example.growingtogether.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Manages user session data and login persistence
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "user_session"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_BIOMETRICS_ENABLED = "biometrics_enabled"
    }

    /**
     * Save user session data when they log in
     */
    fun saveUserSession(username: String, email: String) {
        prefs.edit {
            putString(KEY_USERNAME, username)
            putString(KEY_EMAIL, email)
            putBoolean(KEY_IS_LOGGED_IN, true)
        }
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /**
     * Get saved username
     */
    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    /**
     * Get saved email
     */
    fun getEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }

    /**
     * Clear session data on logout
     */
    fun clearSession() {
        prefs.edit {
            clear()
        }
    }

    /** Save biometric option */
    fun setBiometricsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_BIOMETRICS_ENABLED, enabled) }
    }

    /** Retrieve biometric option */
    fun isBiometricsEnabled(): Boolean {
        return prefs.getBoolean(KEY_BIOMETRICS_ENABLED, false)
    }
}

