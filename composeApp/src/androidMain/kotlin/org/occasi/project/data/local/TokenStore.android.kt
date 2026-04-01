package org.occasi.project.data.local

import android.content.Context
import android.content.SharedPreferences

actual class TokenStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_tokens", Context.MODE_PRIVATE)

    actual fun saveAccessToken(token: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    actual fun saveRefreshToken(token: String) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply()
    }

    actual fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    actual fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    actual fun clearTokens() {
        prefs.edit().clear().apply()
    }

    actual fun hasTokens(): Boolean = getAccessToken() != null

    actual fun saveUserId(id: Long) { prefs.edit().putLong(KEY_USER_ID, id).apply() }
    actual fun saveUserName(name: String) { prefs.edit().putString(KEY_USER_NAME, name).apply() }
    actual fun saveUserEmail(email: String) { prefs.edit().putString(KEY_USER_EMAIL, email).apply() }
    actual fun saveUserPhone(phone: String) { prefs.edit().putString(KEY_USER_PHONE, phone).apply() }
    actual fun getUserId(): Long? = if (prefs.contains(KEY_USER_ID)) prefs.getLong(KEY_USER_ID, 0L) else null
    actual fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)
    actual fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
    actual fun getUserPhone(): String? = prefs.getString(KEY_USER_PHONE, null)

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_EMAIL = "user_email"
        const val KEY_USER_PHONE = "user_phone"
    }
}
