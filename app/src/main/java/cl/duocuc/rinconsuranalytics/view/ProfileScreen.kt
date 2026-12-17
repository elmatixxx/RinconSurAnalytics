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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.navigation.NavController
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.navigations.BottomNavigationBar
import cl.duocuc.rinconsuranalytics.navigations.Screen
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(navController: NavController, viewModel: AuthViewModel, usuario: Usuario) {
    var confirmarSalida by remember { mutableStateOf(false) }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("La próxima vez tendrás que entrar con tu contraseña.") },
            confirmButton = { Button(onClick = viewModel::cerrarSesion) { Text("CERRAR SESIÓN") } },
            dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } }
        )
    }

    Pantalla(
        "Mi perfil",
        avisosDe = viewModel,
        barraInferior = { BottomNavigationBar(navController, usuario.rol) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.AccountCircle, contentDescription = null,
                        modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary
                    )
                    Text(usuario.nombre, style = MaterialTheme.typography.titleLarge)
                    Text(usuario.email, style = MaterialTheme.typography.bodySmall)
                    Text(usuario.rol.nombre, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(usuario.rol.descripcion, style = MaterialTheme.typography.bodySmall)
                }
            }
            OutlinedButton(
                onClick = { navController.navigate(Screen.EditProfile.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Editar perfil o contraseña")
            }
            if (usuario.rol.puedeGestionarUsuarios) {
                OutlinedButton(
                    onClick = { navController.navigate(Screen.Users.route) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Group, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Gestionar usuarios")
                }
                OutlinedButton(
                    onClick = { navController.navigate(Screen.ApiConfig.route) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Dns, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Estado de los servicios")
                }
            }
            Button(
                onClick = { confirmarSalida = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("CERRAR SESIÓN")
            }
        }
    }
}
