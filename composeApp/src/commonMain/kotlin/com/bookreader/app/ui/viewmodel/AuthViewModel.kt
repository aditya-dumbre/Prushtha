package com.bookreader.app.ui.viewmodel

import com.bookreader.app.data.repo.AuthRepository
import com.bookreader.app.domain.models.AuthState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepo: AuthRepository) {
    private val scope = CoroutineScope(Dispatchers.Default)
    val authState: StateFlow<AuthState> = authRepo.authState

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun register(email: String, password: String, displayName: String) {
        scope.launch {
            _loading.value = true
            _error.value = null
            runCatching { authRepo.register(email, password, displayName) }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun login(email: String, password: String) {
        scope.launch {
            _loading.value = true
            _error.value = null
            runCatching { authRepo.login(email, password) }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun logout() = authRepo.logout()
}
