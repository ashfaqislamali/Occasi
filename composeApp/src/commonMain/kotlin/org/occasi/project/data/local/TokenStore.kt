package org.occasi.project.data.local

expect class TokenStore {
    fun saveAccessToken(token: String)
    fun saveRefreshToken(token: String)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun clearTokens()
    fun hasTokens(): Boolean

    fun saveUserId(id: Long)
    fun saveUserName(name: String)
    fun saveUserEmail(email: String)
    fun saveUserPhone(phone: String)
    fun getUserId(): Long?
    fun getUserName(): String?
    fun getUserEmail(): String?
    fun getUserPhone(): String?
}
