package cl.duocuc.rinconsuranalytics.view

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.draw.clip
import cl.duocuc.rinconsuranalytics.data.local.Evidencia
import cl.duocuc.rinconsuranalytics.model.Rol
import cl.duocuc.rinconsuranalytics.util.Textos
import cl.duocuc.rinconsuranalytics.view.components.Avisos
import cl.duocuc.rinconsuranalytics.view.components.CamaraEvidencia
import cl.duocuc.rinconsuranalytics.view.components.FotoMiniatura
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.AnaliticaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.EvidenciasViewModel

/** Indicadores de un acceso y sus fotos de evidencia (CameraX). */
@Composable
fun AccessDetailScreen(
    accesoId: Int,
    analiticaViewModel: AnaliticaViewModel,
    evidenciasViewModel: EvidenciasViewModel,
    rol: Rol,
    onVolver: () -> Unit,
    onRegistrar: () -> Unit
) {
    val state by analiticaViewModel.uiState.collectAsStateWithLifecycle()
    val evidencias by remember(accesoId) { evidenciasViewModel.evidencias(accesoId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var porEliminar by remember { mutableStateOf<Evidencia?>(null) }

    LaunchedEffect(accesoId) { analiticaViewModel.cargar(state.dias, accesoId) }

    porEliminar?.let { evidencia ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar foto") },
            text = { Text("La foto se borrará de este teléfono.") },
            confirmButton = {
                Button(onClick = { evidenciasViewModel.eliminar(evidencia); porEliminar = null }) { Text("ELIMINAR") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }

    Pantalla(Textos.nombreAcceso(accesoId), avisosDe = analiticaViewModel, onVolver = onVolver) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (rol.puedeRegistrar) {
                Button(onClick = onRegistrar, modifier = Modifier.fillMaxWidth()) {
                    Text("REGISTRAR MUESTRA EN ESTE ACCESO")
                }
            }
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fotos del acceso (${evidencias.size})", style = MaterialTheme.typography.titleSmall)
                    if (evidencias.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(evidencias, key = { it.id }) { evidencia ->
                                Box(Modifier.animateItem()) {
                                    FotoMiniatura(
                                        evidencia.ruta, "Foto del acceso $accesoId",
                                        Modifier.size(110.dp).clip(RoundedCornerShape(8.dp))
                                    )
                                    if (rol.puedeRegistrar) {
                                        FilledTonalIconButton(
                                            onClick = { porEliminar = evidencia },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) { Icon(Icons.Default.Delete, contentDescription = "Eliminar foto") }
                                    }
                                }
                            }
                        }
                    }
                    if (rol.puedeRegistrar) {
                        CamaraEvidencia(
                            accesoId,
                            onFoto = { evidenciasViewModel.fotoTomada(accesoId, it) },
                            onError = evidenciasViewModel::fotoFallida
                        )
                        Avisos(evidenciasViewModel)
                    } else if (evidencias.isEmpty()) {
                        Text("No hay fotos en este teléfono.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            SelectorPeriodo(state.dias) { analiticaViewModel.cargar(it, accesoId) }
            if (state.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.datos?.let { ResumenAnalitica(it, state.hallazgo) }
        }
    }
}
