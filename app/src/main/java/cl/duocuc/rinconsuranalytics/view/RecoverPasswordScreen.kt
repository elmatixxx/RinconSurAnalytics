package cl.duocuc.rinconsuranalytics.view

import androidx.compose.animation.AnimatedContent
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
import cl.duocuc.rinconsuranalytics.viewmodel.PasoRecuperacion

/** Recuperación en dos pasos: pedir el código por correo y luego elegir la contraseña nueva. */
@Composable
fun RecoverPasswordScreen(viewModel: AuthViewModel, onVolver: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.reiniciarFormulario() }

    Pantalla("Recuperar contraseña", avisosDe = viewModel, onVolver = onVolver) { innerPadding ->
        AnimatedContent(
            targetState = state.pasoRecuperacion,
            label = "paso",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) { paso ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (paso) {
                    PasoRecuperacion.PEDIR_CODIGO -> {
                        Text("Ingresa el correo de tu cuenta y te enviaremos un código de 6 números.")
                        CampoTexto(
                            email, { email = it; viewModel.limpiarError(Campo.EMAIL) },
                            "Email", Icons.Default.Email, state.errores[Campo.EMAIL], tipo = KeyboardType.Email
                        )
                        BotonCarga("ENVIAR CÓDIGO", state.isLoading, { viewModel.pedirCodigo(email) })
                    }

                    PasoRecuperacion.CAMBIAR_PASSWORD -> {
                        Text("Si $email tiene una cuenta, recibirá un código. Vence en 15 minutos.")
                        CampoTexto(
                            codigo, { codigo = it; viewModel.limpiarError(Campo.CODIGO) },
                            "Código", Icons.Default.Pin, state.errores[Campo.CODIGO], tipo = KeyboardType.Number
                        )
                        CampoTexto(
                            password, { password = it; viewModel.limpiarError(Campo.PASSWORD) },
                            "Contraseña nueva", Icons.Default.Lock, state.errores[Campo.PASSWORD],
                            tipo = KeyboardType.Password, ayuda = "Mínimo 6 caracteres"
                        )
                        CampoTexto(
                            confirmacion, { confirmacion = it; viewModel.limpiarError(Campo.CONFIRMACION) },
                            "Repite la contraseña", Icons.Default.Lock, state.errores[Campo.CONFIRMACION],
                            tipo = KeyboardType.Password
                        )
                        BotonCarga(
                            "CAMBIAR CONTRASEÑA", state.isLoading,
                            { viewModel.restablecer(email, codigo, password, confirmacion) }
                        )
                        TextButton(onClick = viewModel::reiniciarFormulario) { Text("Pedir otro código") }
                    }

                    PasoRecuperacion.LISTO -> {
                        Icon(
                            Icons.Default.CheckCircle, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp).align(Alignment.CenterHorizontally)
                        )
                        Text("Listo, ya puedes entrar con tu contraseña nueva.")
                        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("IR AL LOGIN") }
                    }
                }
            }
        }
    }
}
