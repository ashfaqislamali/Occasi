package org.occasi.project.data.local

import platform.Foundation.NSUserDefaults

actual class TokenStore {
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
        defaults.removeObjectForKey(KEY_USER_ID)
        defaults.removeObjectForKey(KEY_USER_NAME)
        defaults.removeObjectForKey(KEY_USER_EMAIL)
        defaults.removeObjectForKey(KEY_USER_PHONE)
    }

    actual fun hasTokens(): Boolean = getAccessToken() != null

    actual fun saveUserId(id: Long) { defaults.setObject(id, forKey = KEY_USER_ID) }
    actual fun saveUserName(name: String) { defaults.setObject(name, forKey = KEY_USER_NAME) }
    actual fun saveUserEmail(email: String) { defaults.setObject(email, forKey = KEY_USER_EMAIL) }
    actual fun saveUserPhone(phone: String) { defaults.setObject(phone, forKey = KEY_USER_PHONE) }
    actual fun getUserId(): Long? = defaults.objectForKey(KEY_USER_ID)?.let { (it as Number).toLong() }
    actual fun getUserName(): String? = defaults.stringForKey(KEY_USER_NAME)
    actual fun getUserEmail(): String? = defaults.stringForKey(KEY_USER_EMAIL)
    actual fun getUserPhone(): String? = defaults.stringForKey(KEY_USER_PHONE)

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_EMAIL = "user_email"
        const val KEY_USER_PHONE = "user_phone"
    }
}
