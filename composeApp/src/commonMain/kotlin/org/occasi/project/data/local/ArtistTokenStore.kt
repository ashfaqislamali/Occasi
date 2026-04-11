package org.occasi.project.data.local

expect class ArtistTokenStore {
    fun saveAccessToken(token: String)
    fun saveRefreshToken(token: String)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun clearTokens()
    fun hasTokens(): Boolean

    fun saveArtistId(id: Long)
    fun saveArtistName(name: String)
    fun saveArtistEmail(email: String)
    fun getArtistId(): Long?
    fun getArtistName(): String?
    fun getArtistEmail(): String?
}
