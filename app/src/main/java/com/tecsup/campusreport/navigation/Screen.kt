package com.tecsup.campusreport.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Registro : Screen("registro")
    object Home : Screen("home")
    object RegistrarIncidencia : Screen("registrar_incidencia")
    object ListarIncidencias : Screen("listar_incidencias")
}