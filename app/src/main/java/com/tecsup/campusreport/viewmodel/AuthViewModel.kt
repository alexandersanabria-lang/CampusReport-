package com.tecsup.campusreport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.campusreport.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val mensaje: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun usuarioActual(): FirebaseUser? = repository.getCurrentUser()

    fun registrar(correo: String, password: String, confirmarPassword: String) {
        if (correo.isBlank() || password.isBlank() || confirmarPassword.isBlank()) {
            _authState.value = AuthState.Error("Todos los campos son obligatorios")
            return
        }
        if (password != confirmarPassword) {
            _authState.value = AuthState.Error("Las contraseñas no coinciden")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("La contraseña debe tener al menos 6 caracteres")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val resultado = repository.registrar(correo, password)
            _authState.value = resultado.fold(
                onSuccess = { AuthState.Success },
                onFailure = { AuthState.Error(it.message ?: "Error al registrar") }
            )
        }
    }

    fun iniciarSesion(correo: String, password: String) {
        if (correo.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Correo y contraseña son obligatorios")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val resultado = repository.iniciarSesion(correo, password)
            _authState.value = resultado.fold(
                onSuccess = { AuthState.Success },
                onFailure = { AuthState.Error(it.message ?: "Error al iniciar sesión") }
            )
        }
    }

    fun cerrarSesion() {
        repository.cerrarSesion()
        _authState.value = AuthState.Idle
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}