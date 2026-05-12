package com.raktavahini.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Simulates user sessions (Login/Signup) since we are using local storage.
 */
class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("rakta_session", Context.MODE_PRIVATE)

    fun loginUser(donorId: String) {
        prefs.edit().putString("LOGGED_IN_USER_ID", donorId).apply()
    }

    fun logoutUser() {
        prefs.edit().remove("LOGGED_IN_USER_ID").apply()
    }

    fun getLoggedInUserId(): String? {
        return try {
            prefs.getString("LOGGED_IN_USER_ID", null)
        } catch (e: ClassCastException) {
            // It was saved as an Int previously; clear it to avoid future crashes
            prefs.edit().remove("LOGGED_IN_USER_ID").apply()
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return getLoggedInUserId() != null
    }
}
