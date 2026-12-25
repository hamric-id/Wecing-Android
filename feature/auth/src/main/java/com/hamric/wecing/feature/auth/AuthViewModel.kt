package com.hamric.wecing.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch



class AuthViewModel(
    private val authGateway: BackendAuthGateway,
) : ViewModel() {

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private var sessionRestored = false

    fun restoreSessionOnce() {
        if (sessionRestored) return
        sessionRestored = true

        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            authGateway.restoreSession()
                .onSuccess { user ->
                    _state.value = user?.let(AuthUiState::Authenticated) ?: AuthUiState.Idle
                }
                .onFailure {
                    _state.value = AuthUiState.Idle
                }
        }
    }

    fun onGoogleSignInStarted() {
        _state.value = AuthUiState.Loading
    }

    fun onGoogleIdTokenReceived(idToken: String) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            authGateway.exchangeGoogleIdToken(idToken)
                .onSuccess { user -> _state.value = AuthUiState.Authenticated(user) }
                .onFailure { error ->
                    _state.value = AuthUiState.Failed(error.message ?: "Verification failed")
                }
        }
    }

    fun onGoogleSignInFailed(message: String) {
        _state.value = AuthUiState.Failed(message)
    }

    fun signOut() {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            authGateway.signOut()
                .onSuccess { _state.value = AuthUiState.Idle }
                .onFailure { error ->
                    _state.value = AuthUiState.Failed(error.message ?: "Sign-out failed")
                }
        }
    }
}
