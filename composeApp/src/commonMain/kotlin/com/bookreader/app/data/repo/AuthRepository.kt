package com.bookreader.app.data.repo

import com.bookreader.app.data.remote.AuthApi
import com.bookreader.app.data.remote.LoginRequest
import com.bookreader.app.data.remote.RegisterRequest
import com.bookreader.app.domain.models.AuthState
import com.bookreader.app.domain.models.User
import com.bookreader.app.platform.TokenStore
import com.bookreader.app.platform.deleteFile
import com.bookreader.db.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore,
    private val db: AppDatabase
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        val token = tokenStore.getAccessToken()
        _authState.value = if (token != null) {
            // Token exists; user stays authenticated until a 401 invalidates it
            AuthState.Authenticated(User("", "", ""), token)
        } else {
            AuthState.LoggedOut
        }
    }

    suspend fun register(email: String, password: String, displayName: String) {
        val resp = authApi.register(RegisterRequest(email, password, displayName))
        tokenStore.save(resp.accessToken, resp.refreshToken)
        _authState.value = AuthState.Authenticated(
            User(resp.userId, resp.email, resp.displayName), resp.accessToken
        )
    }

    suspend fun login(email: String, password: String) {
        val resp = authApi.login(LoginRequest(email, password))
        tokenStore.save(resp.accessToken, resp.refreshToken)
        _authState.value = AuthState.Authenticated(
            User(resp.userId, resp.email, resp.displayName), resp.accessToken
        )
    }

    fun logout() {
        // Evict all cached book files
        val paths = db.bookQueries.getAllCachedPaths().executeAsList()
        paths.filterNotNull().forEach { deleteFile(it) }
        db.bookQueries.deleteAllBooks()
        db.progressQueries.deleteAllProgress()
        tokenStore.clear()
        _authState.value = AuthState.LoggedOut
    }

    fun onSessionExpired() {
        logout()
    }
}
