/**
 * ===================================================================================
 * COMPONABLE: ApiConfigScreen (Pantalla 8)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Pantalla de Configuración de API REST. Muestra la URL base que usa Retrofit
 * (BuildConfig.API_BASE_URL) y permite probar en vivo la conexión con el backend
 * Spring Boot y con la base de datos Supabase (GET /api/health).
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import cl.duocuc.rinconsuranalytics.BuildConfig
import cl.duocuc.rinconsuranalytics.data.remote.RetrofitClient
import cl.duocuc.rinconsuranalytics.navigations.BottomNavigationBar
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiConfigScreen(
    navController: NavController,
    viewModel: RegisterViewModel
) {
    val context = LocalContext.current
    val estadoConexion by viewModel.estadoConexion.collectAsState()
    val scrollState = rememberScrollState()
    val conectado = estadoConexion.startsWith("Backend UP")

    // Prueba la conexión apenas se abre la pantalla
    LaunchedEffect(Unit) { viewModel.probarConexion() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración API") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Estado de la conexión con el backend (GET /api/health)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ESTADO DEL BACKEND", style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Badge(containerColor = if (conectado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                        Text(estadoConexion, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Backend: Spring Boot + Supabase (PostgreSQL)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
            }

            // Configuración de Retrofit
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("CLIENTE RETROFIT", style = MaterialTheme.typography.titleSmall)
                    Text("• URL base: ${RetrofitClient.BASE_URL}", style = MaterialTheme.typography.bodyMedium)
                    Text("• Conversor: Gson (JSON)", style = MaterialTheme.typography.bodyMedium)
                    Text("• Endpoints: /api/accesos, /api/usuarios, /api/health", style = MaterialTheme.typography.bodyMedium)

                    Button(
                        onClick = {
                            Toast.makeText(context, "Probando conexión con el backend...", Toast.LENGTH_SHORT).show()
                            viewModel.probarConexion()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = estadoConexion != "Verificando..."
                    ) {
                        Text(if (estadoConexion == "Verificando...") "VERIFICANDO..." else "PROBAR CONEXIÓN")
                    }
                }
            }

            // Datos del Dispositivo
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DATOS DEL DISPOSITIVO", style = MaterialTheme.typography.titleSmall)
                    Text("Terminal: Android POS #04", style = MaterialTheme.typography.bodyMedium)
                    Text("App Version: ${BuildConfig.VERSION_NAME} (${if (BuildConfig.DEBUG) "Debug" else "Release"})", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
