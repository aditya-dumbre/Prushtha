package com.bookreader.app.platform

/**
 * Platform-specific secure token storage.
 * Android: EncryptedSharedPreferences
 * Desktop: java.util.prefs.Preferences
 */
expect class TokenStore() {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun save(accessToken: String, refreshToken: String)
    fun clear()
}
