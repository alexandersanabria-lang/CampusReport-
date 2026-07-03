package com.tecsup.campusreport.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tecsup.campusreport.model.Incidencia
import com.tecsup.campusreport.viewmodel.IncidenciaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListarIncidenciasScreen(navController: NavHostController, viewModel: IncidenciaViewModel) {
    val incidencias by viewModel.incidencias.collectAsState()
    val cargando by viewModel.cargando.collectAsState()

    var incidenciaAEliminar by remember { mutableStateOf<Incidencia?>(null) }
    var incidenciaAEditar by remember { mutableStateOf<Incidencia?>(null) }

    LaunchedEffect(Unit) {
        viewModel.cargarIncidencias()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis incidencias") }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (incidencias.isEmpty()) {
                Text(
                    text = "No tienes incidencias registradas",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(incidencias) { incidencia ->
                        IncidenciaCard(
                            incidencia = incidencia,
                            onEditar = { incidenciaAEditar = incidencia },
                            onEliminar = { incidenciaAEliminar = incidencia }
                        )
                    }
                }
            }
        }
    }

    incidenciaAEditar?.let { incidencia ->
        CambiarEstadoDialog(
            incidencia = incidencia,
            onDismiss = { incidenciaAEditar = null },
            onConfirmar = { nuevoEstado ->
                viewModel.actualizarEstado(incidencia.id, nuevoEstado)
                incidenciaAEditar = null
            }
        )
    }

    incidenciaAEliminar?.let { incidencia ->
        AlertDialog(
            onDismissRequest = { incidenciaAEliminar = null },
            title = { Text("Eliminar incidencia") },
            text = { Text("¿Seguro que deseas eliminar \"${incidencia.titulo}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarIncidencia(incidencia.id)
                    incidenciaAEliminar = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { incidenciaAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun IncidenciaCard(
    incidencia: Incidencia,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = incidencia.titulo, style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                }
            }
            Text(text = "Categoría: ${incidencia.categoria}")
            Text(text = "Prioridad: ${incidencia.prioridad}")
            Text(text = "Estado: ${incidencia.estado}")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onEditar) {
                Text("Cambiar estado")
            }
        }
    }
}

@Composable
fun CambiarEstadoDialog(
    incidencia: Incidencia,
    onDismiss: () -> Unit,
    onConfirmar: (String) -> Unit
) {
    val estados = listOf("Pendiente", "En proceso", "Atendido")
    var seleccionado by remember { mutableStateOf(incidencia.estado) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actualizar estado") },
        text = {
            Column {
                estados.forEach { estado ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = seleccionado == estado,
                            onClick = { seleccionado = estado }
                        )
                        Text(text = estado)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(seleccionado) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}