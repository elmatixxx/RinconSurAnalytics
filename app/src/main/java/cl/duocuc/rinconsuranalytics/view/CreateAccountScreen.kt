package cl.duocuc.rinconsuranalytics.view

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
import androidx.compose.ui.text.input.KeyboardType
import cl.duocuc.rinconsuranalytics.util.Campo
import cl.duocuc.rinconsuranalytics.view.components.BotonCarga
import cl.duocuc.rinconsuranalytics.view.components.CampoTexto
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel

@Composable
fun CreateAccountScreen(viewModel: AuthViewModel, onVolver: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.reiniciarFormulario() }

    Pantalla("Crear cuenta", avisosDe = viewModel, onVolver = onVolver) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Tu cuenta parte con el rol Operador. Un administrador puede cambiarlo después.",
                style = MaterialTheme.typography.bodyMedium
            )
            CampoTexto(
                nombre, { nombre = it; viewModel.limpiarError(Campo.NOMBRE) },
                "Nombre completo", Icons.Default.Person, state.errores[Campo.NOMBRE]
            )
            CampoTexto(
                email, { email = it; viewModel.limpiarError(Campo.EMAIL) },
                "Email", Icons.Default.Email, state.errores[Campo.EMAIL], tipo = KeyboardType.Email
            )
            CampoTexto(
                password, { password = it; viewModel.limpiarError(Campo.PASSWORD) },
                "Contraseña", Icons.Default.Lock, state.errores[Campo.PASSWORD],
                tipo = KeyboardType.Password, ayuda = "Mínimo 6 caracteres"
            )
            CampoTexto(
                confirmacion, { confirmacion = it; viewModel.limpiarError(Campo.CONFIRMACION) },
                "Repite la contraseña", Icons.Default.Lock, state.errores[Campo.CONFIRMACION],
                tipo = KeyboardType.Password
            )
            BotonCarga("CREAR CUENTA", state.isLoading, { viewModel.registrar(nombre, email, password, confirmacion) })
        }
    }
}
