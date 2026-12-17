package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.model.UsuarioAdminRequest
import cl.duocuc.rinconsuranalytics.repository.UsuariosRepository
import cl.duocuc.rinconsuranalytics.util.Campo
import cl.duocuc.rinconsuranalytics.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuariosUiState(
    val cargando: Boolean = false,
    val usuarios: List<Usuario> = emptyList(),
    val formularioAbierto: Boolean = false,
    /** Usuario que se está editando; null si el formulario es para uno nuevo. */
    val enEdicion: Usuario? = null,
    val errores: Map<Campo, String> = emptyMap()
)

/** CRUD de usuarios, solo para el administrador. */
class UsuariosViewModel(private val repository: UsuariosRepository) : BaseViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    fun cargar() = conCarga {
        repository.listar()
            .onSuccess { lista -> _uiState.update { it.copy(usuarios = lista) } }
            .onFailure { avisarError(it) }
    }

    fun abrirFormulario(usuario: Usuario? = null) =
        _uiState.update { it.copy(formularioAbierto = true, enEdicion = usuario, errores = emptyMap()) }

    fun cerrarFormulario() = _uiState.update { it.copy(formularioAbierto = false, enEdicion = null) }

    fun limpiarError(campo: Campo) = _uiState.update { it.copy(errores = it.errores - campo) }

    fun guardar(nombre: String, email: String, password: String, rolId: Int) {
        val id = _uiState.value.enEdicion?.id
        val errores = Validaciones.usuarioAdmin(nombre, email, password, esNuevo = id == null)
        _uiState.update { it.copy(errores = errores) }
        if (errores.isNotEmpty() || _uiState.value.cargando) return

        conCarga {
            val request = UsuarioAdminRequest(nombre.trim(), email.trim(), password.ifEmpty { null }, rolId)
            repository.guardar(id, request)
                .onSuccess { guardado ->
                    _uiState.update { estado ->
                        val resto = estado.usuarios.filterNot { it.id == guardado.id }
                        estado.copy(usuarios = (resto + guardado).sortedBy { it.nombre.lowercase() })
                    }
                    cerrarFormulario()
                    avisar(if (id == null) "Usuario creado" else "Usuario actualizado")
                }
                .onFailure { avisarError(it) }
        }
    }

    fun eliminar(usuario: Usuario) {
        val id = usuario.id ?: return
        conCarga {
            repository.eliminar(id)
                .onSuccess {
                    _uiState.update { estado -> estado.copy(usuarios = estado.usuarios.filterNot { it.id == id }) }
                    avisar("Usuario eliminado")
                }
                .onFailure { avisarError(it) }
        }
    }

    private fun conCarga(accion: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            accion()
            _uiState.update { it.copy(cargando = false) }
        }
    }
}
