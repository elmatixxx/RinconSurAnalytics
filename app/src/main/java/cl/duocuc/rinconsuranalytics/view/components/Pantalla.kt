package cl.duocuc.rinconsuranalytics.view.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duocuc.rinconsuranalytics.viewmodel.BaseViewModel

/** Estructura común: barra superior, barra inferior opcional y Snackbar con los avisos del ViewModel. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pantalla(
    titulo: String,
    avisosDe: BaseViewModel,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {},
    barraInferior: @Composable () -> Unit = {},
    botonFlotante: @Composable () -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    if (onVolver != null) {
                        IconButton(onClick = onVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = acciones,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = barraInferior,
        floatingActionButton = botonFlotante,
        snackbarHost = { Avisos(avisosDe) },
        content = contenido
    )
}

@Composable
fun Avisos(viewModel: BaseViewModel) {
    val host = remember { SnackbarHostState() }
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    var esError by remember { mutableStateOf(false) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            esError = it.esError
            host.showSnackbar(it.texto, withDismissAction = true)
            viewModel.mensajeMostrado()
        }
    }
    SnackbarHost(host) { datos ->
        if (esError) {
            Snackbar(
                datos,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                dismissActionContentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        } else {
            Snackbar(datos)
        }
    }
}

/** Botón principal que cambia su texto por un indicador mientras se espera al servidor. */
@Composable
fun BotonCarga(texto: String, cargando: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, enabled = !cargando, modifier = modifier.fillMaxWidth().height(50.dp)) {
        AnimatedContent(targetState = cargando, label = "boton") { esperando ->
            if (esperando) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) else Text(texto)
        }
    }
}

/** Barra horizontal que crece hasta su valor. */
@Composable
fun BarraDato(etiqueta: String, valor: String, proporcion: Float) {
    var destino by remember { mutableStateOf(0f) }
    LaunchedEffect(proporcion) { destino = proporcion }
    val animada by animateFloatAsState(destino, tween(700), label = "barra")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(etiqueta, style = MaterialTheme.typography.bodySmall)
            Text(valor, style = MaterialTheme.typography.bodySmall)
        }
        LinearProgressIndicator(progress = { animada }, modifier = Modifier.fillMaxWidth())
    }
}
