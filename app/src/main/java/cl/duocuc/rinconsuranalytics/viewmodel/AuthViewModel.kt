/**
 * ===================================================================================
 * CLASE VIEWMODEL: AuthViewModel
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Maneja el inicio de sesión y la creación de cuenta contra el backend.
 * Flujo:  Vista -> AuthViewModel -> RinconSurRepository -> Retrofit -> Spring Boot -> Supabase
 *
 * Expone un único `StateFlow<AuthUiState>` que la vista observa con collectAsState():
 *  - isLoading: muestra el indicador de carga y deshabilita el botón
 *  - error:     mensaje a mostrar (validación local o respuesta del backend)
 *  - usuario:   usuario autenticado; cuando deja de ser null la vista navega al Dashboard
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.repository.RinconSurRepository
import cl.duocuc.rinconsuranalytics.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val usuario: Usuario? = null
)

class AuthViewModel(
    private val repository: RinconSurRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /** Valida localmente y, si está OK, llama a POST /api/usuarios/login. */
    fun login(email: String, password: String) {
        val errorLocal = Validaciones.validarLogin(email, password)
        if (errorLocal != null) {
            _uiState.update { it.copy(error = errorLocal) }
            return
        }

        // viewModelScope: la corrutina se cancela sola si el ViewModel se destruye
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.login(email, password)
                .onSuccess { usuario ->
                    _uiState.update { it.copy(isLoading = false, usuario = usuario) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Error al iniciar sesión") }
                }
        }
    }

    /** Valida localmente y, si está OK, llama a POST /api/usuarios para crear la cuenta. */
    fun registrar(nombre: String, email: String, password: String) {
        val errorLocal = Validaciones.validarRegistro(nombre, email, password)
        if (errorLocal != null) {
            _uiState.update { it.copy(error = errorLocal) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.registrarUsuario(nombre, email, password)
                .onSuccess { usuario ->
                    _uiState.update { it.copy(isLoading = false, usuario = usuario) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "No se pudo crear la cuenta") }
                }
        }
    }

    /** La vista lo llama después de mostrar el error (Toast/Snackbar). */
    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    /** Al cerrar sesión se olvida el usuario autenticado. */
    fun cerrarSesion() {
        _uiState.value = AuthUiState()
    }
}
