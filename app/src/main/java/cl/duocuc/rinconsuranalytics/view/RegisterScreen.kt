/**
 * ===================================================================================
 * COMPONABLE: RegisterScreen (Pantalla 5)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Pantalla de Registro de Muestra. Contiene el formulario validado para capturar
 * datos de conteo (acceso, dirección de flujo, tipo de cliente, edad, género y observaciones).
 * Envía los datos al backend (POST /api/accesos) mediante el ViewModel + Retrofit y
 * limpia automáticamente el formulario tras guardar para evitar duplicados.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.view

import cl.duocuc.rinconsuranalytics.model.Rol
import cl.duocuc.rinconsuranalytics.view.components.BotonCarga
import cl.duocuc.rinconsuranalytics.view.components.CampoTexto
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import cl.duocuc.rinconsuranalytics.navigations.BottomNavigationBar
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    rol: Rol
) {
    val state by viewModel.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    Pantalla(
        "Registro de muestra",
        avisosDe = viewModel,
        barraInferior = { BottomNavigationBar(navController, rol) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Seleccionar Acceso
            Text("1. Seleccionar Acceso", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..4).forEach { accId ->
                    FilterChip(
                        selected = state.accesoSeleccionado == accId,
                        onClick = { viewModel.onAccesoChanged(accId) },
                        label = { Text("Acc $accId") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Dirección del Flujo
            Text("2. Dirección del Flujo", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.esIngreso,
                    onClick = { viewModel.onDireccionChanged(true) },
                    label = { Text("⤵ Entrada") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = !state.esIngreso,
                    onClick = { viewModel.onDireccionChanged(false) },
                    label = { Text("⤴ Salida") },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. Tipo de Cliente
            Text("3. Tipo de Cliente", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ElevatedCard(
                    onClick = { viewModel.onTipoClienteChanged(false) },
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (!state.esComprador) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚶 Tránsito", style = MaterialTheme.typography.bodyMedium)
                        Text("Sin compra", style = MaterialTheme.typography.labelSmall)
                    }
                }
                ElevatedCard(
                    onClick = { viewModel.onTipoClienteChanged(true) },
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (state.esComprador) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛍 Comprador", style = MaterialTheme.typography.labelSmall)
                        Text("Con ticket", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // 4. Segmento de Edad
            Text("4. Segmento de Edad", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Joven (<25)", "Adulto (25-60)", "Senior (>60)").forEach { rango ->
                    FilterChip(
                        selected = state.rangoEtario == rango,
                        onClick = { viewModel.onRangoEtarioChanged(rango) },
                        label = { Text(rango, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // 5. Género Estimado
            Text("5. Género Estimado", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Hombre", "Mujer", "Otro").forEach { gen ->
                    FilterChip(
                        selected = state.genero == gen,
                        onClick = { viewModel.onGeneroChanged(gen) },
                        label = { Text(gen) }
                    )
                }
            }

            // 6. Acompañantes
            Text("6. Acompañantes", style = MaterialTheme.typography.titleSmall)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Personas acompañantes:")
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = { viewModel.onAcompanantesChanged(-1) }) { Text("-") }
                        Text("${state.numeroAcompanantes}", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { viewModel.onAcompanantesChanged(1) }) { Text("+") }
                    }
                }
            }

            // 7. Observaciones
            CampoTexto(
                valor = state.observaciones,
                onCambio = viewModel::onObservacionesChanged,
                etiqueta = "Observaciones (opcional)",
                icono = Icons.Default.EditNote,
                error = state.errorObservaciones,
                ayuda = "${state.observaciones.length} / 500"
            )

            // Botón Guardar
            BotonCarga("GUARDAR REGISTRO", state.isGuardando, {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.guardarRegistro()
            })
        }
    }
}
