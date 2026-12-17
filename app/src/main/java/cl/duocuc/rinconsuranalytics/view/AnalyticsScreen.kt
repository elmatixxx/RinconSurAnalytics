package cl.duocuc.rinconsuranalytics.view

import cl.duocuc.rinconsuranalytics.util.porcentaje
import androidx.compose.animation.Crossfade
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
import androidx.navigation.NavController
import cl.duocuc.rinconsuranalytics.model.Analitica
import cl.duocuc.rinconsuranalytics.model.Rol
import cl.duocuc.rinconsuranalytics.model.Tramo
import cl.duocuc.rinconsuranalytics.navigations.BottomNavigationBar
import cl.duocuc.rinconsuranalytics.view.components.BarraDato
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.AnaliticaViewModel

private val PERIODOS = listOf(1 to "Hoy", 7 to "7 días", 30 to "30 días")

@Composable
fun AnalyticsScreen(navController: NavController, viewModel: AnaliticaViewModel, rol: Rol) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar(state.dias) }

    Pantalla(
        "Analítica",
        avisosDe = viewModel,
        barraInferior = { BottomNavigationBar(navController, rol) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SelectorPeriodo(state.dias, viewModel::cargar)
            if (state.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            Crossfade(state.datos, label = "analitica") { datos ->
                if (datos != null) ResumenAnalitica(datos, state.hallazgo)
            }
        }
    }
}

@Composable
fun SelectorPeriodo(dias: Int, onElegir: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PERIODOS.forEach { (valor, texto) ->
            FilterChip(selected = dias == valor, onClick = { onElegir(valor) }, label = { Text(texto) })
        }
    }
}

/** Se usa en Analítica (toda la tienda) y en el detalle de cada acceso. */
@Composable
fun ResumenAnalitica(datos: Analitica, hallazgo: String) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ElevatedCard(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Indicador("Muestras", datos.total.toString())
                Indicador("Tránsito", datos.transito.toString())
                Indicador("Compras", "${datos.compradores} (${datos.porcentajeCompra}%)")
            }
        }
        if (datos.porHora.isNotEmpty()) {
            TarjetaBarras("Muestras por hora", datos.porHora) { it.total.toString() }
            TarjetaBarras("Rango etario", datos.porRangoEtario) { "${porcentaje(it.total, datos.total)}%" }
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.secondaryContainer)) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Lightbulb, contentDescription = null)
                Text(hallazgo, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(titulo, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TarjetaBarras(titulo: String, tramos: List<Tramo>, valor: (Tramo) -> String) {
    val maximo = tramos.maxOfOrNull { it.total } ?: return
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall)
            tramos.forEach { BarraDato(it.etiqueta, valor(it), it.total.toFloat() / maximo) }
        }
    }
}
