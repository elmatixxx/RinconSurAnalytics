package cl.duocuc.rinconsuranalytics.view

import android.os.Build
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
import cl.duocuc.rinconsuranalytics.BuildConfig
import cl.duocuc.rinconsuranalytics.data.remote.OpenMeteoApi
import cl.duocuc.rinconsuranalytics.view.components.BotonCarga
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.ConexionViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.EstadoServicio

/** Diagnóstico para el administrador: muestra si cada microservicio responde. */
@Composable
fun ApiConfigScreen(viewModel: ConexionViewModel, onVolver: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.probar() }

    Pantalla("Estado de los servicios", avisosDe = viewModel, onVolver = onVolver) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaServicio("ms-usuarios", BuildConfig.USUARIOS_URL, state.usuarios)
            TarjetaServicio("ms-accesos", BuildConfig.ACCESOS_URL, state.accesos)
            BotonCarga("PROBAR CONEXIÓN", state.verificando, viewModel::probar)
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Este dispositivo", style = MaterialTheme.typography.titleSmall)
                    Text("${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}")
                    Text("Versión de la app: ${BuildConfig.VERSION_NAME}")
                    Text("API externa: ${OpenMeteoApi.BASE_URL}")
                }
            }
        }
    }
}

@Composable
private fun TarjetaServicio(nombre: String, url: String, estado: EstadoServicio) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                if (estado.conectado) Icons.Default.CheckCircle else Icons.Default.CloudOff,
                contentDescription = if (estado.conectado) "Conectado" else "Sin conexión",
                tint = if (estado.conectado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Column {
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                Text(url, style = MaterialTheme.typography.bodySmall)
                Text(estado.detalle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
