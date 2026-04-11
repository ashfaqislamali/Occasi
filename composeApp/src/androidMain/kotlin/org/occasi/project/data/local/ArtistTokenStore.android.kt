package org.occasi.project.data.local

import android.content.Context
import android.content.SharedPreferences

actual class ArtistTokenStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("artist_auth_tokens", Context.MODE_PRIVATE)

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

    actual fun saveArtistId(id: Long) { prefs.edit().putLong(KEY_ARTIST_ID, id).apply() }
    actual fun saveArtistName(name: String) { prefs.edit().putString(KEY_ARTIST_NAME, name).apply() }
    actual fun saveArtistEmail(email: String) { prefs.edit().putString(KEY_ARTIST_EMAIL, email).apply() }
    actual fun getArtistId(): Long? = if (prefs.contains(KEY_ARTIST_ID)) prefs.getLong(KEY_ARTIST_ID, 0L) else null
    actual fun getArtistName(): String? = prefs.getString(KEY_ARTIST_NAME, null)
    actual fun getArtistEmail(): String? = prefs.getString(KEY_ARTIST_EMAIL, null)

    private companion object {
        const val KEY_ACCESS_TOKEN = "artist_access_token"
        const val KEY_REFRESH_TOKEN = "artist_refresh_token"
        const val KEY_ARTIST_ID = "artist_id"
        const val KEY_ARTIST_NAME = "artist_name"
        const val KEY_ARTIST_EMAIL = "artist_email"
    }
}
