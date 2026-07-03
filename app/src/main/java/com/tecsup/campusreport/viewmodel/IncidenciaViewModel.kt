package com.tecsup.campusreport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.campusreport.model.Incidencia
import com.tecsup.campusreport.repository.IncidenciaRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class IncidenciaViewModel : ViewModel() {

    private val repository = IncidenciaRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _incidencias = MutableStateFlow<List<Incidencia>>(emptyList())
    val incidencias: StateFlow<List<Incidencia>> = _incidencias

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    fun crearIncidencia(
        titulo: String,
        descripcion: String,
        categoria: String,
        prioridad: String,
        estado: String,
        fecha: String,
        onExito: () -> Unit
    ) {
        val usuario = auth.currentUser
        if (usuario == null) {
            _mensaje.value = "Debes iniciar sesión"
            return
        }
        if (titulo.isBlank() || descripcion.isBlank() || categoria.isBlank() ||
            prioridad.isBlank() || fecha.isBlank()
        ) {
            _mensaje.value = "Todos los campos son obligatorios"
            return
        }

        val incidencia = Incidencia(
            titulo = titulo,
            descripcion = descripcion,
            categoria = categoria,
            prioridad = prioridad,
            estado = estado,
            fecha = fecha,
            uidUsuario = usuario.uid,
            correoUsuario = usuario.email ?: "",
            fechaRegistro = System.currentTimeMillis()
        )

        viewModelScope.launch {
            _cargando.value = true
            val resultado = repository.crearIncidencia(incidencia)
            _cargando.value = false
            resultado.fold(
                onSuccess = {
                    _mensaje.value = "Incidencia registrada correctamente"
                    onExito()
                },
                onFailure = { _mensaje.value = it.message ?: "Error al registrar" }
            )
        }
    }

    fun cargarIncidencias() {
        val usuario = auth.currentUser ?: return
        viewModelScope.launch {
            _cargando.value = true
            val resultado = repository.listarIncidenciasPorUsuario(usuario.uid)
            _cargando.value = false
            resultado.fold(
                onSuccess = { _incidencias.value = it },
                onFailure = { _mensaje.value = it.message ?: "Error al cargar" }
            )
        }
    }

    fun actualizarEstado(id: String, nuevoEstado: String) {
        viewModelScope.launch {
            val resultado = repository.actualizarEstado(id, nuevoEstado)
            resultado.fold(
                onSuccess = { cargarIncidencias() },
                onFailure = { _mensaje.value = it.message ?: "Error al actualizar" }
            )
        }
    }

    fun eliminarIncidencia(id: String) {
        viewModelScope.launch {
            val resultado = repository.eliminarIncidencia(id)
            resultado.fold(
                onSuccess = { cargarIncidencias() },
                onFailure = { _mensaje.value = it.message ?: "Error al eliminar" }
            )
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}