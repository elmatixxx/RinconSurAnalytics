package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.data.datastore.SesionStore
import cl.duocuc.rinconsuranalytics.model.PerfilRequest
import cl.duocuc.rinconsuranalytics.model.Sesion
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.repository.ApiException
import cl.duocuc.rinconsuranalytics.repository.UsuariosRepository
import cl.duocuc.rinconsuranalytics.util.Campo
import cl.duocuc.rinconsuranalytics.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

enum class PasoRecuperacion { PEDIR_CODIGO, CAMBIAR_PASSWORD, LISTO }

data class AuthUiState(
    val isLoading: Boolean = false,
    val usuario: Usuario? = null,
    val errores: Map<Campo, String> = emptyMap(),
    val haySesionGuardada: Boolean = false,
    val pasoRecuperacion: PasoRecuperacion = PasoRecuperacion.PEDIR_CODIGO,
    val perfilGuardado: Boolean = false
)

/** Sesión del usuario: login, registro, huella, recuperación de contraseña y perfil. */
class AuthViewModel(
    private val repository: UsuariosRepository,
    private val sesionStore: SesionStore
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val guardada = sesionStore.leerGuardada()
            _uiState.update { it.copy(haySesionGuardada = guardada != null) }
        }
    }

    fun login(email: String, password: String) {
        if (!formularioValido(Validaciones.login(email, password))) return
        enviar { repository.login(email, password).onSuccess { entrar(it) } }
    }

    fun registrar(nombre: String, email: String, password: String, confirmacion: String) {
        if (!formularioValido(Validaciones.registro(nombre, email, password, confirmacion))) return
        enviar { repository.registrar(nombre, email, password).onSuccess { entrar(it) } }
    }

    /**
     * Se llama después de validar la huella. Confirma la sesión con el servidor;
     * si no hay conexión deja entrar igual, para poder registrar muestras sin internet.
     */
    fun reanudarSesion() {
        enviar {
            val guardada = sesionStore.leerGuardada()
                ?: return@enviar Result.failure<Usuario>(IllegalStateException("Inicia sesión con tu contraseña"))
            sesionStore.abrir(guardada)
            repository.miPerfil()
                .onSuccess { entrar(guardada.copy(usuario = it)) }
                .recoverCatching { e ->
                    if (e is ApiException && e.code in SESION_INVALIDA) {
                        sesionStore.cerrar()
                        _uiState.update { it.copy(haySesionGuardada = false) }
                    }
                    if (e !is IOException) throw e
                    entrar(guardada)
                    guardada.usuario
                }
        }
    }

    fun pedirCodigo(email: String) {
        val error = Validaciones.validarEmail(email)
        if (!formularioValido(if (error == null) emptyMap() else mapOf(Campo.EMAIL to error))) return
        enviar {
            repository.pedirCodigo(email).onSuccess {
                _uiState.update { it.copy(pasoRecuperacion = PasoRecuperacion.CAMBIAR_PASSWORD) }
            }
        }
    }

    fun restablecer(email: String, codigo: String, password: String, confirmacion: String) {
        if (!formularioValido(Validaciones.restablecer(codigo, password, confirmacion))) return
        enviar {
            repository.restablecer(email, codigo, password).onSuccess {
                _uiState.update { it.copy(pasoRecuperacion = PasoRecuperacion.LISTO) }
            }
        }
    }

    fun actualizarPerfil(nombre: String, email: String, actual: String, nueva: String, confirmacion: String) {
        if (!formularioValido(Validaciones.perfil(nombre, email, actual, nueva, confirmacion))) return
        enviar {
            val request = PerfilRequest(nombre.trim(), email.trim(), actual, nueva.ifEmpty { null })
            repository.actualizarPerfil(request).onSuccess { usuario ->
                sesionStore.token?.let { sesionStore.abrir(Sesion(it, usuario)) }
                _uiState.update { it.copy(usuario = usuario, perfilGuardado = true) }
                avisar("Perfil actualizado")
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sesionStore.cerrar()
            _uiState.value = AuthUiState()
        }
    }

    /** Borra el error de un campo apenas el usuario lo corrige. */
    fun limpiarError(campo: Campo) {
        _uiState.update { it.copy(errores = it.errores - campo) }
    }

    /** Deja limpio el formulario al entrar a una pantalla. */
    fun reiniciarFormulario() {
        _uiState.update {
            it.copy(errores = emptyMap(), pasoRecuperacion = PasoRecuperacion.PEDIR_CODIGO, perfilGuardado = false)
        }
    }

    private fun formularioValido(errores: Map<Campo, String>): Boolean {
        _uiState.update { it.copy(errores = errores) }
        return errores.isEmpty()
    }

    private suspend fun entrar(sesion: Sesion) {
        sesionStore.abrir(sesion)
        _uiState.update { it.copy(usuario = sesion.usuario, haySesionGuardada = true) }
    }

    private fun enviar(accion: suspend () -> Result<*>) {
        if (_uiState.value.isLoading) return // evita el doble toque
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            accion().onFailure { avisarError(it) }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private companion object {
        /** Token vencido o cuenta eliminada. */
        val SESION_INVALIDA = listOf(401, 404)
    }
}
