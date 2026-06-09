package com.bookreader.app.platform

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

private lateinit var appContext: Context

fun initTokenStoreContext(context: Context) {
    appContext = context.applicationContext
}

actual class TokenStore actual constructor() {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            appContext,
            "bookreader_tokens",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    actual fun getAccessToken(): String? = prefs.getString("access_token", null)
    actual fun getRefreshToken(): String? = prefs.getString("refresh_token", null)
    actual fun save(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString("access_token", accessToken)
            .putString("refresh_token", refreshToken)
            .apply()
    }
    actual fun clear() {
        prefs.edit().clear().apply()
    }
}
