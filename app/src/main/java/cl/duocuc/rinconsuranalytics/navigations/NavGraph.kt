package cl.duocuc.rinconsuranalytics.navigations

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.view.*
import cl.duocuc.rinconsuranalytics.viewmodel.AnaliticaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ConexionViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.EvidenciasViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.UsuariosViewModel

private const val DURACION = 300

@Composable
fun NavGraph(
    authViewModel: AuthViewModel,
    registerViewModel: RegisterViewModel,
    analiticaViewModel: AnaliticaViewModel,
    climaViewModel: ClimaViewModel,
    usuariosViewModel: UsuariosViewModel,
    conexionViewModel: ConexionViewModel,
    evidenciasViewModel: EvidenciasViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val usuario = authState.usuario
    val volver: () -> Unit = { navController.popBackStack() }

    /** Pantalla que solo se dibuja con sesión iniciada. */
    fun NavGraphBuilder.privada(screen: Screen, contenido: @Composable (Usuario) -> Unit) =
        composable(screen.route) { usuario?.let { contenido(it) } }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        enterTransition = { fadeIn(tween(DURACION)) + slideIntoContainer(SlideDirection.Start, tween(DURACION)) { it / 6 } },
        exitTransition = { fadeOut(tween(DURACION / 2)) },
        popEnterTransition = { fadeIn(tween(DURACION)) },
        popExitTransition = { fadeOut(tween(DURACION / 2)) + slideOutOfContainer(SlideDirection.End, tween(DURACION)) { it / 6 } }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onRecuperar = { navController.navigate(Screen.RecoverPassword.route) },
                onCrearCuenta = { navController.navigate(Screen.CreateAccount.route) }
            )
        }
        composable(Screen.CreateAccount.route) { CreateAccountScreen(authViewModel, volver) }
        composable(Screen.RecoverPassword.route) { RecoverPasswordScreen(authViewModel, volver) }

        privada(Screen.Dashboard) { DashboardScreen(navController, registerViewModel, climaViewModel, it.rol) }
        privada(Screen.Register) { RegisterScreen(navController, registerViewModel, it.rol) }
        privada(Screen.History) { HistoryScreen(navController, registerViewModel, it) }
        privada(Screen.Analytics) { AnalyticsScreen(navController, analiticaViewModel, it.rol) }
        privada(Screen.Profile) { ProfileScreen(navController, authViewModel, it) }
        privada(Screen.EditProfile) { EditProfileScreen(authViewModel, it, volver) }
        privada(Screen.Users) { UsersScreen(usuariosViewModel, it, volver) }
        privada(Screen.ApiConfig) { ApiConfigScreen(conexionViewModel, volver) }

        composable(
            Screen.AccessDetail.route,
            arguments = listOf(navArgument("accesoId") { type = NavType.IntType })
        ) { entry: NavBackStackEntry ->
            val accesoId = entry.arguments?.getInt("accesoId") ?: 1
            usuario?.let {
                AccessDetailScreen(
                    accesoId = accesoId,
                    analiticaViewModel = analiticaViewModel,
                    evidenciasViewModel = evidenciasViewModel,
                    rol = it.rol,
                    onVolver = volver,
                    onRegistrar = {
                        registerViewModel.onAccesoChanged(accesoId)
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
        }
    }

    // Va después del NavHost para que el grafo ya exista.
    // Al iniciar sesión entra al Dashboard; al cerrarla (o si Android reinició la app) vuelve al login.
    LaunchedEffect(usuario?.id) {
        registerViewModel.setUsuario(usuario)
        val enPublica = navController.currentDestination?.route in Screen.publicas
        val destino = when {
            usuario != null && enPublica -> Screen.Dashboard
            usuario == null && !enPublica -> Screen.Login
            else -> return@LaunchedEffect
        }
        navController.navigate(destino.route) { popUpTo(0) { inclusive = true } }
    }
}
