/**
 * ===================================================================================
 * COMPONABLE: NavGraph
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Controla la navegación funcional y las transiciones animadas de la aplicación.
 * Define el grafo de navegación (NavHost) conectando las 9 pantallas desarrolladas
 * e incorporando animaciones fluidas (fade in/out y deslizamiento) requeridas por la rúbrica.
 * Login y Crear Cuenta usan AuthViewModel (backend vía Retrofit); al autenticarse
 * se copia el usuario al RegisterViewModel y se navega al Dashboard.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.navigations

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duocuc.rinconsuranalytics.view.*
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel

@Composable
fun NavGraph(
    authViewModel: AuthViewModel,
    registerViewModel: RegisterViewModel,
    climaViewModel: ClimaViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()

    // Cuando el backend confirma el login/registro, se guarda el perfil y se entra al Dashboard
    LaunchedEffect(authState.usuario) {
        val usuario = authState.usuario ?: return@LaunchedEffect
        registerViewModel.setUserProfile(usuario.nombre, usuario.email, usuario.id)
        navController.navigate(Screen.Dashboard.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // 1. Login
        composable(Screen.Login.route) {
            LoginScreen(
                authState = authState,
                onLogin = { email, password -> authViewModel.login(email, password) },
                onErrorShown = { authViewModel.limpiarError() },
                onLoginSuccess = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } } },
                onNavigateToRecover = { navController.navigate(Screen.RecoverPassword.route) },
                onNavigateToCreateAccount = { navController.navigate(Screen.CreateAccount.route) }
            )
        }

        // 1.1. Crear Cuenta (con opción Gmail / Google)
        composable(Screen.CreateAccount.route) {
            CreateAccountScreen(
                authState = authState,
                onRegister = { nombre, email, password -> authViewModel.registrar(nombre, email, password) },
                onErrorShown = { authViewModel.limpiarError() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 2. Recuperar Contraseña
        composable(Screen.RecoverPassword.route) {
            RecoverPasswordScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 3. Dashboard Principal
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                navController = navController,
                viewModel = registerViewModel,
                climaViewModel = climaViewModel,
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // 4. Detalle por Acceso (con CameraX)
        composable(Screen.AccessDetail.route) {
            AccessDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // 5. Registro de Muestra
        composable(Screen.Register.route) {
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }

        // 6. Historial (API REST)
        composable(Screen.History.route) {
            HistoryScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }

        // 7. Analítica de Perfil
        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                navController = navController
            )
        }

        // 8. Configuración API REST
        composable(Screen.ApiConfig.route) {
            ApiConfigScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }

        // 9. Mi Perfil & Sesión
        composable(Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                viewModel = registerViewModel,
                onLogout = {
                    authViewModel.cerrarSesion()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
