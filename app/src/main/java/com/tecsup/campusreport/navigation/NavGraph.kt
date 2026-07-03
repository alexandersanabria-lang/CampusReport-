package com.tecsup.campusreport.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tecsup.campusreport.screens.HomeScreen
import com.tecsup.campusreport.screens.ListarIncidenciasScreen
import com.tecsup.campusreport.screens.LoginScreen
import com.tecsup.campusreport.screens.RegistrarIncidenciaScreen
import com.tecsup.campusreport.screens.RegistroScreen
import com.tecsup.campusreport.viewmodel.AuthViewModel
import com.tecsup.campusreport.viewmodel.IncidenciaViewModel

@Composable
fun NavGraph() {
    val navController: NavHostController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val incidenciaViewModel: IncidenciaViewModel = viewModel()

    val startDestination =
        if (authViewModel.usuarioActual() != null) Screen.Home.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Login.route) {
            LoginScreen(navController = navController, viewModel = authViewModel)
        }

        composable(Screen.Registro.route) {
            RegistroScreen(navController = navController, viewModel = authViewModel)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController = navController, authViewModel = authViewModel)
        }

        composable(Screen.RegistrarIncidencia.route) {
            RegistrarIncidenciaScreen(navController = navController, viewModel = incidenciaViewModel)
        }

        composable(Screen.ListarIncidencias.route) {
            ListarIncidenciasScreen(navController = navController, viewModel = incidenciaViewModel)
        }
    }
}