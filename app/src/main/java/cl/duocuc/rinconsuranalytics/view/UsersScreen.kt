package cl.duocuc.rinconsuranalytics.view

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import cl.duocuc.rinconsuranalytics.model.Operador
import cl.duocuc.rinconsuranalytics.model.Rol
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.util.Campo
import cl.duocuc.rinconsuranalytics.view.components.CampoTexto
import cl.duocuc.rinconsuranalytics.view.components.Pantalla
import cl.duocuc.rinconsuranalytics.viewmodel.UsuariosUiState
import cl.duocuc.rinconsuranalytics.viewmodel.UsuariosViewModel

/** CRUD de usuarios. Solo se llega aquí con el rol Administrador. */
@Composable
fun UsersScreen(viewModel: UsuariosViewModel, usuarioActual: Usuario, onVolver: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }

    porEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar la cuenta de ${usuario.nombre}? Sus muestras se conservan.") },
            confirmButton = {
                Button(onClick = { viewModel.eliminar(usuario); porEliminar = null }) { Text("ELIMINAR") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
    if (state.formularioAbierto) {
        FormularioUsuario(state, viewModel, esCuentaPropia = state.enEdicion?.id == usuarioActual.id)
    }

    Pantalla(
        "Usuarios",
        avisosDe = viewModel,
        onVolver = onVolver,
        botonFlotante = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.abrirFormulario() },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = "Nuevo usuario") },
                text = { Text("Nuevo") }
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            if (state.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.usuarios, key = { it.id ?: 0 }) { usuario ->
                    ElevatedCard(Modifier.fillMaxWidth().animateItem()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(usuario.email, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    usuario.rol.nombre, style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(onClick = { viewModel.abrirFormulario(usuario) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar a ${usuario.nombre}")
                            }
                            if (usuario.id != usuarioActual.id) {
                                IconButton(onClick = { porEliminar = usuario }) {
                                    Icon(
                                        Icons.Default.Delete, contentDescription = "Eliminar a ${usuario.nombre}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioUsuario(state: UsuariosUiState, viewModel: UsuariosViewModel, esCuentaPropia: Boolean) {
    val editado = state.enEdicion
    var nombre by rememberSaveable { mutableStateOf(editado?.nombre.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(editado?.email.orEmpty()) }
    var password by rememberSaveable { mutableStateOf("") }
    var rolId by rememberSaveable { mutableIntStateOf(editado?.tipoUsuarioId ?: Operador.id) }

    AlertDialog(
        onDismissRequest = viewModel::cerrarFormulario,
        title = { Text(if (editado == null) "Nuevo usuario" else "Editar usuario") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CampoTexto(
                    nombre, { nombre = it; viewModel.limpiarError(Campo.NOMBRE) },
                    "Nombre", Icons.Default.Person, state.errores[Campo.NOMBRE]
                )
                CampoTexto(
                    email, { email = it; viewModel.limpiarError(Campo.EMAIL) },
                    "Email", Icons.Default.Email, state.errores[Campo.EMAIL], tipo = KeyboardType.Email
                )
                CampoTexto(
                    password, { password = it; viewModel.limpiarError(Campo.PASSWORD) },
                    "Contraseña", Icons.Default.Lock, state.errores[Campo.PASSWORD], tipo = KeyboardType.Password,
                    ayuda = if (editado == null) "Mínimo 6 caracteres" else "En blanco para no cambiarla"
                )
                Text("Rol", style = MaterialTheme.typography.labelLarge)
                // Un administrador no puede quitarse su propio rol
                val roles = if (esCuentaPropia) Rol.todos.filter { it.id == rolId } else Rol.todos
                roles.forEach { rol ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = rolId == rol.id, onClick = { rolId = rol.id })
                        Text(rol.nombre, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { viewModel.guardar(nombre, email, password, rolId) }, enabled = !state.cargando) {
                Text("GUARDAR")
            }
        },
        dismissButton = { TextButton(onClick = viewModel::cerrarFormulario) { Text("Cancelar") } }
    )
}
