package org.occasi.project.data.local

import platform.Foundation.NSUserDefaults

actual class ArtistTokenStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual fun saveAccessToken(token: String) {
        defaults.setObject(token, forKey = KEY_ACCESS_TOKEN)
    }

    actual fun saveRefreshToken(token: String) {
        defaults.setObject(token, forKey = KEY_REFRESH_TOKEN)
    }

    actual fun getAccessToken(): String? = defaults.stringForKey(KEY_ACCESS_TOKEN)

    actual fun getRefreshToken(): String? = defaults.stringForKey(KEY_REFRESH_TOKEN)

    actual fun clearTokens() {
        defaults.removeObjectForKey(KEY_ACCESS_TOKEN)
        defaults.removeObjectForKey(KEY_REFRESH_TOKEN)
        defaults.removeObjectForKey(KEY_ARTIST_ID)
        defaults.removeObjectForKey(KEY_ARTIST_NAME)
        defaults.removeObjectForKey(KEY_ARTIST_EMAIL)
    }

    actual fun hasTokens(): Boolean = getAccessToken() != null

    actual fun saveArtistId(id: Long) { defaults.setObject(id, forKey = KEY_ARTIST_ID) }
    actual fun saveArtistName(name: String) { defaults.setObject(name, forKey = KEY_ARTIST_NAME) }
    actual fun saveArtistEmail(email: String) { defaults.setObject(email, forKey = KEY_ARTIST_EMAIL) }
    actual fun getArtistId(): Long? = defaults.objectForKey(KEY_ARTIST_ID)?.let { (it as Number).toLong() }
    actual fun getArtistName(): String? = defaults.stringForKey(KEY_ARTIST_NAME)
    actual fun getArtistEmail(): String? = defaults.stringForKey(KEY_ARTIST_EMAIL)

    private companion object {
        const val KEY_ACCESS_TOKEN = "artist_access_token"
        const val KEY_REFRESH_TOKEN = "artist_refresh_token"
        const val KEY_ARTIST_ID = "artist_id"
        const val KEY_ARTIST_NAME = "artist_name"
        const val KEY_ARTIST_EMAIL = "artist_email"
    }
}
