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
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.util.Campo
import cl.duocuc.rinconsuranalytics.view.components.BotonCarga
import cl.duocuc.rinconsuranalytics.view.components.CampoTexto
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel

@Composable
fun EditProfileScreen(viewModel: AuthViewModel, usuario: Usuario, onVolver: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var nombre by rememberSaveable { mutableStateOf(usuario.nombre) }
    var email by rememberSaveable { mutableStateOf(usuario.email) }
    var actual by rememberSaveable { mutableStateOf("") }
    var nueva by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.reiniciarFormulario() }
    LaunchedEffect(state.perfilGuardado) {
        if (state.perfilGuardado) {
            viewModel.reiniciarFormulario()
            onVolver()
        }
    }

    Pantalla("Editar perfil", avisosDe = viewModel, onVolver = onVolver) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto(
                nombre, { nombre = it; viewModel.limpiarError(Campo.NOMBRE) },
                "Nombre completo", Icons.Default.Person, state.errores[Campo.NOMBRE]
            )
            CampoTexto(
                email, { email = it; viewModel.limpiarError(Campo.EMAIL) },
                "Email", Icons.Default.Email, state.errores[Campo.EMAIL], tipo = KeyboardType.Email
            )
            CampoTexto(
                nueva, { nueva = it; viewModel.limpiarError(Campo.PASSWORD) },
                "Contraseña nueva (opcional)", Icons.Default.Lock, state.errores[Campo.PASSWORD],
                tipo = KeyboardType.Password, ayuda = "Déjala en blanco para no cambiarla"
            )
            CampoTexto(
                confirmacion, { confirmacion = it; viewModel.limpiarError(Campo.CONFIRMACION) },
                "Repite la contraseña nueva", Icons.Default.Lock, state.errores[Campo.CONFIRMACION],
                tipo = KeyboardType.Password
            )
            HorizontalDivider()
            CampoTexto(
                actual, { actual = it; viewModel.limpiarError(Campo.PASSWORD_ACTUAL) },
                "Contraseña actual", Icons.Default.Key, state.errores[Campo.PASSWORD_ACTUAL],
                tipo = KeyboardType.Password, ayuda = "Necesaria para guardar cualquier cambio"
            )
            BotonCarga(
                "GUARDAR CAMBIOS", state.isLoading,
                { viewModel.actualizarPerfil(nombre, email, actual, nueva, confirmacion) }
            )
        }
    }
}
