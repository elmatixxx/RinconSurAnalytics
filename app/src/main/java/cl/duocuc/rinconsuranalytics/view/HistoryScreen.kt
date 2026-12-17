/**
 * ===================================================================================
 * COMPONABLE: HistoryScreen (Pantalla 6)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Pantalla de Historial. Al abrirse pide los registros al backend (GET /api/accesos)
 * a través de RegisterViewModel + Retrofit y los observa con `collectAsState`.
 * Permite filtrar por tipo (Todos, Tránsito, Compradores), editar un registro
 * (PUT /api/accesos/{id}), eliminarlo (DELETE /api/accesos/{id}) y recargar la lista.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.view

import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.util.Validaciones
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.data.local.MuestraPendiente
import androidx.compose.material.icons.filled.CloudUpload
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import android.widget.Toast
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.navigations.BottomNavigationBar
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    usuario: Usuario
) {
    val accesses by viewModel.accesos.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val pendientes by viewModel.pendientes.collectAsStateWithLifecycle()
    var filtro by remember { mutableStateOf("Todos") }
    var editingAccess by remember { mutableStateOf<Acceso?>(null) }
    var deletingAccess by remember { mutableStateOf<Acceso?>(null) }

    // Al entrar a la pantalla se piden los datos al backend
    LaunchedEffect(Unit) { viewModel.cargarAccesos() }

    // Confirmación antes de eliminar
    deletingAccess?.let { access ->
        AlertDialog(
            onDismissRequest = { deletingAccess = null },
            title = { Text("Eliminar registro") },
            text = { Text("¿Eliminar la muestra del Acceso ${access.accesoId}? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(onClick = {
                    access.id?.let { viewModel.eliminarAcceso(it) }
                    deletingAccess = null
                }) { Text("ELIMINAR") }
            },
            dismissButton = {
                TextButton(onClick = { deletingAccess = null }) { Text("Cancelar") }
            }
        )
    }

    val filteredList = accesses.filter { access ->
        when (filtro) {
            "Tránsito" -> !access.esComprador
            "Compradores" -> access.esComprador
            else -> true
        }
    }

    // Diálogo de Edición
    editingAccess?.let { access ->
        var generoEdit by remember { mutableStateOf(access.genero ?: "Hombre") }
        var acompanantesEdit by remember { mutableStateOf(access.numeroAcompanantes) }
        var obsEdit by remember { mutableStateOf(access.observaciones ?: "") }
        var esCompradorEdit by remember { mutableStateOf(access.esComprador) }

        AlertDialog(
            onDismissRequest = { editingAccess = null },
            title = { Text("Editar Registro de Muestra") },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Acceso #${access.accesoId}", style = MaterialTheme.typography.titleSmall)

                    // Tipo de Cliente
                    Text("Tipo de Cliente:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !esCompradorEdit,
                            onClick = { esCompradorEdit = false },
                            label = { Text("Tránsito") }
                        )
                        FilterChip(
                            selected = esCompradorEdit,
                            onClick = { esCompradorEdit = true },
                            label = { Text("Comprador") }
                        )
                    }

                    // Género
                    Text("Género:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Hombre", "Mujer", "Otro").forEach { g ->
                            FilterChip(
                                selected = generoEdit == g,
                                onClick = { generoEdit = g },
                                label = { Text(g) }
                            )
                        }
                    }

                    // Acompañantes
                    Text("Acompañantes: $acompanantesEdit", style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { if (acompanantesEdit > 0) acompanantesEdit-- }) { Text("-") }
                        Text("$acompanantesEdit", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { if (acompanantesEdit < Validaciones.MAX_ACOMPANANTES) acompanantesEdit++ }) { Text("+") }
                    }

                    // Observaciones
                    val errorObs = Validaciones.validarObservaciones(obsEdit)
                    OutlinedTextField(
                        value = obsEdit,
                        onValueChange = { obsEdit = it },
                        label = { Text("Observaciones") },
                        isError = errorObs != null,
                        supportingText = errorObs?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = Validaciones.validarObservaciones(obsEdit) == null,
                    onClick = {
                        val updated = access.copy(
                            genero = generoEdit,
                            numeroAcompanantes = acompanantesEdit,
                            observaciones = obsEdit.ifBlank { null },
                            esComprador = esCompradorEdit
                        )
                        viewModel.updateAccess(updated)
                        editingAccess = null
                    }
                ) {
                    Text("GUARDAR CAMBIOS")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingAccess = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Pantalla(
        "Historial",
        avisosDe = viewModel,
        acciones = {
            IconButton(onClick = { viewModel.cargarAccesos() }, enabled = !cargando) {
                Icon(Icons.Default.Refresh, contentDescription = "Recargar")
            }
        },
        barraInferior = { BottomNavigationBar(navController, usuario.rol) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filtros
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Tránsito", "Compradores").forEach { f ->
                    FilterChip(
                        selected = filtro == f,
                        onClick = { filtro = f },
                        label = { Text(f) }
                    )
                }
            }

            if (pendientes.isNotEmpty()) {
                PendientesCard(pendientes, cargando, { viewModel.cargarAccesos() }, { viewModel.descartarPendiente(it) })
            }

            if (cargando && accesses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay registros para mostrar.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredList, key = { it.id ?: 0 }) { access ->
                        val tipoStr = if (access.esComprador) "🛍 Comprador" else "🚶 Tránsito (${access.rangoEtario})"
                        val direccionStr = if (access.esIngreso) "⤵ Entrada" else "⤴ Salida"
                        val fechaStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(access.timestamp ?: 0L))

                        ElevatedCard(modifier = Modifier.fillMaxWidth().animateItem()) {
                            Column(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Acceso ${access.accesoId} - $tipoStr", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Los botones dependen del rol; el backend valida lo mismo
                                        if (usuario.rol.puedeEditar(access, usuario.id)) {
                                            IconButton(onClick = { editingAccess = access }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Editar")
                                            }
                                        }
                                        if (usuario.rol.puedeEliminar) {
                                            IconButton(onClick = { deletingAccess = access }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }

                                Text("• Dirección: $direccionStr • Género: ${access.genero ?: "N/A"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("• Acompañantes: ${access.numeroAcompanantes} persona(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                
                                if (!access.observaciones.isNullOrBlank()) {
                                    Text("• Obs: \"${access.observaciones}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }

                                Text(fechaStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Muestras guardadas en Room que todavía no llegan al servidor. */
@Composable
private fun PendientesCard(
    pendientes: List<MuestraPendiente>,
    enviando: Boolean,
    onEnviar: () -> Unit,
    onDescartar: (MuestraPendiente) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Pendientes de envío: ${pendientes.size}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onEnviar, enabled = !enviando) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Enviar")
                }
            }
            LazyColumn(Modifier.heightIn(max = 160.dp)) {
                items(pendientes, key = { it.codigoCliente }) { muestra ->
                    Row(Modifier.animateItem(), verticalAlignment = Alignment.CenterVertically) {
                        val hora = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(muestra.timestamp))
                        Text(
                            "Acceso ${muestra.accesoId} · $hora" + (muestra.ultimoError?.let { "\n$it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDescartar(muestra) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Descartar muestra pendiente")
                        }
                    }
                }
            }
        }
    }
}
