package cl.duocuc.rinconsuranalytics.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.fragment.app.FragmentActivity
import cl.duocuc.rinconsuranalytics.R
import cl.duocuc.rinconsuranalytics.theme.Petroleo
import cl.duocuc.rinconsuranalytics.util.Campo
import cl.duocuc.rinconsuranalytics.view.components.Avisos
import cl.duocuc.rinconsuranalytics.view.components.BotonCarga
import cl.duocuc.rinconsuranalytics.view.components.CampoTexto
import cl.duocuc.rinconsuranalytics.view.components.pedirBiometria
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onRecuperar: () -> Unit,
    onCrearCuenta: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var errorBiometria by remember { mutableStateOf<String?>(null) }
    val activity = LocalContext.current as? FragmentActivity

    LaunchedEffect(Unit) { viewModel.reiniciarFormulario() }

    Scaffold(snackbarHost = { Avisos(viewModel) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "Logo Rincón Sur",
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp)).background(Petroleo)
            )
            Text("Rincón Sur", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("Conteo y segmentación de accesos", style = MaterialTheme.typography.bodyMedium)

            CampoTexto(
                valor = email,
                onCambio = { email = it; viewModel.limpiarError(Campo.EMAIL) },
                etiqueta = "Email",
                icono = Icons.Default.Email,
                error = state.errores[Campo.EMAIL],
                tipo = KeyboardType.Email,
                habilitado = !state.isLoading
            )
            CampoTexto(
                valor = password,
                onCambio = { password = it; viewModel.limpiarError(Campo.PASSWORD) },
                etiqueta = "Contraseña",
                icono = Icons.Default.Lock,
                error = state.errores[Campo.PASSWORD],
                tipo = KeyboardType.Password,
                habilitado = !state.isLoading
            )
            TextButton(onClick = onRecuperar, modifier = Modifier.align(Alignment.End)) {
                Text("¿Olvidaste tu contraseña?")
            }
            BotonCarga("INICIAR SESIÓN", state.isLoading, onClick = { viewModel.login(email, password) })

            // Solo aparece si ya hubo un login con contraseña en este teléfono
            AnimatedVisibility(state.haySesionGuardada && activity != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedButton(
                        onClick = {
                            errorBiometria = null
                            activity?.let {
                                pedirBiometria(it, onExito = viewModel::reanudarSesion, onError = { e -> errorBiometria = e })
                            }
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Entrar con huella o rostro")
                    }
                    errorBiometria?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            TextButton(onClick = onCrearCuenta) { Text("¿No tienes cuenta? Regístrate") }
        }
    }
}
