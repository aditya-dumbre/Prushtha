package com.bookreader.app.platform

import java.util.prefs.Preferences

actual class TokenStore actual constructor() {
    private val prefs: Preferences = Preferences.userRoot().node("com/bookreader/app/tokens")

    actual fun getAccessToken(): String? = prefs.get("access_token", null)
    actual fun getRefreshToken(): String? = prefs.get("refresh_token", null)
    actual fun save(accessToken: String, refreshToken: String) {
        prefs.put("access_token", accessToken)
        prefs.put("refresh_token", refreshToken)
        prefs.flush()
    }
    actual fun clear() {
        prefs.remove("access_token")
        prefs.remove("refresh_token")
        prefs.flush()
    }
}
