package com.example.uas_kel3.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.uas_kel3.BuildConfig
import com.example.uas_kel3.data.remote.User

/** Menyimpan token Sanctum dan data singkat user yang sedang login. */
object SessionManager {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    }

    val token: String? get() = prefs.getString("token", null)
    val isLoggedIn: Boolean get() = token != null
    val userId: Int get() = prefs.getInt("user_id", 0)
    val role: String? get() = prefs.getString("role", null)
    val name: String? get() = prefs.getString("name", null)
    val isOwner: Boolean get() = role == "owner"

    var baseUrl: String
        get() = prefs.getString("base_url", null) ?: BuildConfig.BASE_URL
        set(value) = prefs.edit { putString("base_url", value) }

    fun save(token: String, user: User) {
        prefs.edit { putString("token", token) }
        saveUser(user)
    }

    fun saveUser(user: User) {
        prefs.edit {
            putInt("user_id", user.id)
            putString("role", user.role)
            putString("name", user.name)
        }
    }

    fun clear() {
        prefs.edit {
            remove("token")
            remove("user_id")
            remove("role")
            remove("name")
        }
    }
}
