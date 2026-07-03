package com.tecsup.campusreport.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tecsup.campusreport.navigation.Screen
import com.tecsup.campusreport.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, authViewModel: AuthViewModel) {
    val usuario = authViewModel.usuarioActual()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("CampusReport") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sesión iniciada como:",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = usuario?.email ?: "",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { navController.navigate(Screen.RegistrarIncidencia.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar incidencia")
            }
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { navController.navigate(Screen.ListarIncidencias.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Listar incidencias")
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    authViewModel.cerrarSesion()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}