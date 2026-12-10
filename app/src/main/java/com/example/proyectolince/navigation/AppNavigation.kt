package com.example.proyectolince.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectolince.data.AppDatabase
import com.example.proyectolince.data.RegistroRepository
import com.example.proyectolince.data.SessionManager
import com.example.proyectolince.ui.screens.*
import com.example.proyectolince.ui.theme.ProveedorIdioma
import com.example.proyectolince.ui.tour.LocalTourTargets          // NUEVO
import com.example.proyectolince.ui.tour.TourOverlay               // NUEVO
import com.example.proyectolince.ui.tour.TourPasos                 // NUEVO
import com.example.proyectolince.ui.tour.TourTargets               // NUEVO
import com.example.proyectolince.ui.viewmodel.DetalleViewModel
import com.example.proyectolince.ui.viewmodel.DetalleViewModelFactory
import com.example.proyectolince.ui.viewmodel.LoginViewModel
import com.example.proyectolince.ui.viewmodel.TourViewModel        // NUEVO
import kotlinx.coroutines.launch

private fun NavController.navigateTab(route: String) {
    navigate(route) {
        popUpTo("servicios") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val contexto = LocalContext.current.applicationContext
    val database = AppDatabase.getDatabase(contexto)
    val repository = RegistroRepository(database.registroDao())
    val sessionManager = remember { SessionManager(contexto) }

    val nombreUsuario by sessionManager.nombreFlow.collectAsState(initial = "Operador")
    val rolUsuario by sessionManager.rolFlow.collectAsState(initial = "DRIVER")
    val emailUsuario by sessionManager.emailFlow.collectAsState(initial = "")
    val oficinaCodigo by sessionManager.oficinaCodigoFlow.collectAsState(initial = null)
    val idUsuario by sessionManager.recursoIdFlow.collectAsState(initial = null)
    val telefonoUsuario by sessionManager.telefonoFlow.collectAsState(initial = "+56 9 8765 4321")
    val turnoUsuario by sessionManager.turnoFlow.collectAsState(initial = "Mañana (06:00 - 14:00)")
    val idiomaActual by sessionManager.idiomaFlow.collectAsState(initial = "es")

    // ======================= NUEVO: TUTORIAL =======================
    // ViewModel del tutorial (guarda el consejo actual y si ya se vio).
    val tourViewModel: TourViewModel = viewModel()
    val tourState by tourViewModel.estado.collectAsState()

    // Registro donde cada botón guarda su posición (lo llenan los Modifier.tourTarget).
    val tourTargets = remember { TourTargets() }

    // Ruta (pantalla) en la que estamos ahora mismo.
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    // 1) Al llegar a "servicios" por primera vez, arranca el tutorial (si nunca se vio).
    LaunchedEffect(rutaActual) {
        if (rutaActual == "servicios") tourViewModel.iniciarSiEsPrimeraVez()
    }

    // 2) Cada vez que cambia el consejo, llevamos al usuario a la pantalla de ese consejo.
    LaunchedEffect(tourState.activo, tourState.indice) {
        if (tourState.activo) {
            val paso = TourPasos.lista[tourState.indice]
            if (rutaActual != paso.ruta) navController.navigateTab(paso.ruta)
        }
    }
    // ===============================================================

    ProveedorIdioma(codigoIdioma = idiomaActual) {
        // NUEVO: ponemos el registro de posiciones a disposición de TODAS las pantallas.
        CompositionLocalProvider(LocalTourTargets provides tourTargets) {

            // NUEVO: Box para poder dibujar el tutorial ENCIMA del NavHost.
            Box(modifier = Modifier.fillMaxSize()) {

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {

                    composable("login") {
                        val loginViewModel: LoginViewModel = viewModel()
                        LoginScreen(
                            viewModel = loginViewModel,
                            idiomaActual = idiomaActual,
                            onCambiarIdioma = { nuevoIdioma ->
                                scope.launch { sessionManager.saveLanguage(nuevoIdioma) }
                            },
                            onLoginSuccess = {
                                navController.navigate("servicios") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("servicios") {
                        ServiciosScreen(
                            nombreUsuario = nombreUsuario,
                            rolUsuario = rolUsuario,
                            idUsuario = idUsuario,
                            onNavigateToDetalle = { servicioId ->
                                navController.navigate("detalle/$servicioId")
                            },
                            onNavigateToDisponibilidad = { navController.navigateTab("disponibilidad") },
                            onNavigateToNotificaciones = { navController.navigateTab("notificaciones") },
                            onNavigateToPerfil = { navController.navigateTab("perfil") }
                        )
                    }

                    composable(
                        route = "detalle/{servicioId}",
                        arguments = listOf(navArgument("servicioId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val servicioId = backStackEntry.arguments?.getString("servicioId") ?: ""
                        val detalleViewModel: DetalleViewModel = viewModel(
                            factory = DetalleViewModelFactory(repository, sessionManager)
                        )

                        DetalleScreen(
                            servicioId = servicioId,
                            inicialUsuario = nombreUsuario.firstOrNull()?.uppercase() ?: "D",
                            rolUsuario = rolUsuario,
                            viewModel = detalleViewModel,
                            onVolver = { navController.popBackStack() },
                            onNavigateToServicios = { navController.navigateTab("servicios") },
                            onNavigateToDisponibilidad = { navController.navigateTab("disponibilidad") },
                            onNavigateToNotificaciones = { navController.navigateTab("notificaciones") },
                            onNavigateToPerfil = { navController.navigateTab("perfil") }
                        )
                    }

                    composable("disponibilidad") {
                        DisponibilidadScreen(
                            onNavigateToServicios = { navController.navigateTab("servicios") },
                            onNavigateToNotificaciones = { navController.navigateTab("notificaciones") },
                            onNavigateToPerfil = { navController.navigateTab("perfil") }
                        )
                    }

                    composable("notificaciones") {
                        NotificacionesScreen(
                            onNavigateToServicios = { navController.navigateTab("servicios") },
                            onNavigateToDetalle = { navController.navigateTab("servicios") },
                            onNavigateToDisponibilidad = { navController.navigateTab("disponibilidad") },
                            onNavigateToPerfil = { navController.navigateTab("perfil") }
                        )
                    }

                    composable("perfil") {
                        PerfilScreen(
                            nombreUsuario = nombreUsuario,
                            rolUsuario = rolUsuario,
                            telefonoUsuario = telefonoUsuario,
                            turnoUsuario = turnoUsuario,
                            idiomaActual = idiomaActual,
                            onCambiarIdioma = { nuevoIdioma ->
                                scope.launch { sessionManager.saveLanguage(nuevoIdioma) }
                            },
                            onVolver = { navController.navigateTab("servicios") },
                            onNavigateToEditarPerfil = { navController.navigate("editar_perfil") },
                            onNavigateToServicios = { navController.navigateTab("servicios") },
                            onNavigateToDetalle = { navController.navigateTab("servicios") },
                            onNavigateToDisponibilidad = { navController.navigateTab("disponibilidad") },
                            onNavigateToNotificaciones = { navController.navigateTab("notificaciones") },
                            // NUEVO: botón "Ver tutorial de nuevo" del Perfil.
                            onVerTutorial = { tourViewModel.reiniciar() },
                            onCerrarSesion = {
                                scope.launch { sessionManager.clearSession() }
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("editar_perfil") {
                        EditarPerfilScreen(
                            nombreActual = nombreUsuario,
                            rolUsuario = rolUsuario,
                            emailUsuario = emailUsuario,
                            oficinaCodigo = oficinaCodigo ?: "SCL",
                            recursoId = idUsuario,
                            telefonoActual = telefonoUsuario,
                            turnoActual = turnoUsuario,
                            onGuardarCambios = { nuevoNombre, nuevoTelefono, nuevoTurno ->
                                scope.launch {
                                    sessionManager.actualizarPerfil(nuevoNombre, nuevoTelefono, nuevoTurno)
                                }
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }

                // ================= NUEVO: CAPA DEL TUTORIAL =================
                // Va DESPUÉS del NavHost dentro del Box, así se dibuja encima de todo.
                if (tourState.activo) {
                    TourOverlay(
                        pasos = TourPasos.lista,
                        indice = tourState.indice,
                        onSiguiente = {
                            val eraUltimo = tourState.indice == TourPasos.lista.size - 1
                            tourViewModel.siguiente()
                            // Al terminar, volvemos a Servicios para dejar la app lista.
                            if (eraUltimo) navController.navigateTab("servicios")
                        },
                        onAnterior = { tourViewModel.anterior() },
                        onTerminar = {
                            tourViewModel.terminar()
                            navController.navigateTab("servicios")
                        }
                    )
                }
                // =============================================================
            }
        }
    }
}