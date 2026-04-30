package com.itesca.edu.alzheimer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itesca.edu.alzheimer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    val isLoggedIn: Boolean
        get() = repo.isLoggedIn

    val currentUserEmail: String
        get() = repo.currentUser?.email ?: ""

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("Completa todos los campos")
            return
        }
        viewModelScope.launch {
            _state.value = AuthState.Loading
            repo.login(email, password).fold(
                onSuccess = { _state.value = AuthState.Success },
                onFailure = {
                    _state.value = AuthState.Error(
                        it.localizedMessage ?: "Error al iniciar sesión"
                    )
                }
            )
        }
    }

    fun register(email: String, password: String, confirm: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("Completa todos los campos")
            return
        }
        if (password != confirm) {
            _state.value = AuthState.Error("Las contraseñas no coinciden")
            return
        }
        if (password.length < 6) {
            _state.value = AuthState.Error("La contraseña debe tener al menos 6 caracteres")
            return
        }
        viewModelScope.launch {
            _state.value = AuthState.Loading
            repo.register(email, password).fold(
                onSuccess = { _state.value = AuthState.Success },
                onFailure = {
                    _state.value = AuthState.Error(
                        it.localizedMessage ?: "Error al registrarse"
                    )
                }
            )
        }
    }

    fun logout() {
        repo.logout()
        _state.value = AuthState.Idle
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }
}
