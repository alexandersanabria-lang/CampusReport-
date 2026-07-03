package com.tecsup.campusreport.repository

import com.tecsup.campusreport.model.Incidencia
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class IncidenciaRepository {

    private val db = FirebaseFirestore.getInstance()
    private val coleccion = db.collection("incidencias")

    suspend fun crearIncidencia(incidencia: Incidencia): Result<Unit> {
        return try {
            val docRef = coleccion.document()
            val nueva = incidencia.copy(id = docRef.id)
            docRef.set(nueva).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listarIncidenciasPorUsuario(uid: String): Result<List<Incidencia>> {
        return try {
            val snapshot = coleccion.whereEqualTo("uidUsuario", uid).get().await()
            val lista = snapshot.toObjects(Incidencia::class.java)
            Result.success(lista)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarEstado(id: String, nuevoEstado: String): Result<Unit> {
        return try {
            coleccion.document(id).update("estado", nuevoEstado).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarIncidencia(id: String): Result<Unit> {
        return try {
            coleccion.document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}