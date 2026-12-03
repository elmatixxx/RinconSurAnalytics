/**
 * ===================================================================================
 * COMPONABLE: DashboardScreen (Pantalla 3)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Pantalla principal del Panel de Control (Dashboard). Muestra los flujos totales,
 * tasas de conversión y barras de estado por cada acceso, calculados por el backend
 * (GET /api/accesos/estadisticas vía Retrofit). El chip "Sync" vuelve a pedir los datos.
 * Incluye la tarjeta "Clima en Plaza Norte" con datos de la API EXTERNA Open-Meteo
 * (ClimaViewModel), separada de los datos del backend propio.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import cl.duocuc.rinconsuranalytics.navigations.BottomNavigationBar
import cl.duocuc.rinconsuranalytics.navigations.Screen
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaUiState
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Nombre de cada acceso físico de la tienda. */
private fun nombreAcceso(id: Int): String = when (id) {
    1 -> "Acceso 1: Conn. Mall Norte"
    2 -> "Acceso 2: Tienda Vecina"
    3 -> "Acceso 3"
    4 -> "Acceso 4"
    else -> "Acceso $id"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    climaViewModel: ClimaViewModel,
    onNavigateToRegister: () -> Unit
) {
    val scrollState = rememberScrollState()
    val stats by viewModel.estadisticas.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val fechaHoy = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }

    val climaState by climaViewModel.uiState.collectAsState()

    // Cada vez que se abre el Dashboard se piden las estadísticas (backend) y el clima (API externa)
    LaunchedEffect(Unit) {
        viewModel.cargarEstadisticas()
        climaViewModel.cargarClima()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Rincón Sur - Accesos", style = MaterialTheme.typography.titleMedium)
                        Text(fechaHoy, style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    AssistChip(
                        onClick = { viewModel.cargarEstadisticas() },
                        enabled = !cargando,
                        label = { Text(if (cargando) "..." else "Sync") },
                        leadingIcon = { Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                },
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
            // Fila de Tarjetas Resumen
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("FLUJO TOTAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${stats.total}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        Text("${stats.porcentajeTransito}% Tránsito", style = MaterialTheme.typography.bodySmall)
                    }
                }
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("CONVERSIÓN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${stats.porcentajeConversion}%", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
                        Text("${stats.compradores} Compras", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Tarjeta de la API externa (Open-Meteo)
            ClimaCard(estado = climaState, onReintentar = { climaViewModel.cargarClima() })

            Text("ESTADO POR ACCESO", style = MaterialTheme.typography.titleSmall)

            if (cargando && stats.porAcceso.isEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Una tarjeta por cada acceso con los datos del backend
            stats.porAcceso.forEach { acceso ->
                val pctTransito = (acceso.proporcionTransito * 100).toInt()
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().clickable {
                        navController.navigate(Screen.AccessDetail.route)
                    }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(nombreAcceso(acceso.accesoId), style = MaterialTheme.typography.titleMedium)
                            Text("${acceso.total} pers.", style = MaterialTheme.typography.bodyMedium)
                        }
                        LinearProgressIndicator(progress = { acceso.proporcionTransito }, modifier = Modifier.fillMaxWidth())
                        Text(
                            if (acceso.total == 0L) "Sin registros" else "$pctTransito% Tránsito / ${100 - pctTransito}% Compra",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Button(
                onClick = onNavigateToRegister,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("NUEVA MUESTRA DE REGISTRO")
            }
        }
    }
}

/**
 * Tarjeta con el clima actual de Plaza Norte obtenido desde la API externa Open-Meteo.
 * Muestra carga, error con botón reintentar, o los datos + recomendación operativa.
 */
@Composable
private fun ClimaCard(estado: ClimaUiState, onReintentar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CLIMA EN PLAZA NORTE", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }

            val clima = estado.clima
            when {
                estado.isLoading && clima == null -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                estado.error != null && clima == null -> {
                    Text(estado.error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }

                clima != null -> {
                    Text(
                        "${clima.temperatura}°C · ${estado.descripcion}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        "Humedad ${clima.humedad}% · Viento ${clima.viento} km/h",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(estado.recomendacion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text("Fuente: Open-Meteo API", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}
