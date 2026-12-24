package com.kidslearning.alphabettracer.data

import android.content.Context
import android.content.SharedPreferences
import com.kidslearning.alphabettracer.model.LearningLanguage
import java.security.MessageDigest

data class ChildProfile(
    val name: String,
    val age: Int,
    val username: String
)

/**
 * Stores local child sign-up account details and per-language tracing progress
 * using SharedPreferences so the app works completely offline.
 */
class UserPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean =
        prefs.getBoolean(KEY_IS_LOGGED_IN, false) && hasRegisteredAccount()

    fun hasRegisteredAccount(): Boolean =
        !prefs.getString(KEY_USERNAME, null).isNullOrBlank()

    fun getProfile(): ChildProfile? {
        val name = prefs.getString(KEY_CHILD_NAME, null) ?: return null
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val age = prefs.getInt(KEY_AGE, 5)
        return ChildProfile(name = name, age = age, username = username)
    }

    fun signUp(name: String, age: Int, username: String, password: String): Boolean {
        val cleanName = name.trim()
        val cleanUser = username.trim().lowercase()
        if (cleanName.isEmpty() || cleanUser.isEmpty() || password.length < 4) {
            return false
        }
        prefs.edit()
            .putString(KEY_CHILD_NAME, cleanName)
            .putInt(KEY_AGE, age)
            .putString(KEY_USERNAME, cleanUser)
            .putString(KEY_PASSWORD_HASH, sha256(password))
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
        return true
    }

    fun login(username: String, password: String): Boolean {
        val savedUser = prefs.getString(KEY_USERNAME, null) ?: return false
        val savedHash = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
        val matches = savedUser == username.trim().lowercase() && savedHash == sha256(password)
        if (matches) {
            prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
        }
        return matches
    }

    fun logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }

    fun setSelectedLanguage(language: LearningLanguage) {
        prefs.edit().putString(KEY_SELECTED_LANGUAGE, language.id).apply()
    }

    fun getSelectedLanguage(): LearningLanguage =
        LearningLanguage.fromId(prefs.getString(KEY_SELECTED_LANGUAGE, null))

    fun markLetterCompleted(language: LearningLanguage, symbol: String) {
        val key = completedKey(language)
        val updated = getCompletedLetters(language).toMutableSet().apply { add(symbol) }
        prefs.edit().putStringSet(key, updated).apply()
    }

    fun getCompletedLetters(language: LearningLanguage): Set<String> =
        prefs.getStringSet(completedKey(language), emptySet())?.toSet() ?: emptySet()

    private fun completedKey(language: LearningLanguage): String =
        "completed_${language.id}"

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val PREFS_NAME = "kids_alphabet_tracer_prefs"
        const val KEY_CHILD_NAME = "child_name"
        const val KEY_AGE = "child_age"
        const val KEY_USERNAME = "username"
        const val KEY_PASSWORD_HASH = "password_hash"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
        const val KEY_SELECTED_LANGUAGE = "selected_language"
    }
}
