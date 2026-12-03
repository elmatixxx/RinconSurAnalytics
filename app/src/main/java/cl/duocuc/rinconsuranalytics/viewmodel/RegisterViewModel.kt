/**
 * ===================================================================================
 * CLASE VIEWMODEL: RegisterViewModel
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * ViewModel de la arquitectura MVVM para las muestras de conteo.
 * Antes leía/escribía en Room; ahora consume la API REST a través del repositorio
 * (Retrofit -> Spring Boot -> Supabase).
 *
 * Estados expuestos (StateFlow) que las vistas observan con collectAsState():
 *  - uiState       -> formulario de registro + perfil + mensajes de éxito/error
 *  - accesos       -> lista del Historial (GET /api/accesos)
 *  - estadisticas  -> tarjetas del Dashboard (GET /api/accesos/estadisticas)
 *  - cargando      -> true mientras hay una petición de lista/estadísticas en curso
 *  - estadoConexion-> texto de la pantalla Configuración API (GET /api/health)
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.data.datastore.UserPreferencesManager
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.RegisterUiState
import cl.duocuc.rinconsuranalytics.repository.RinconSurRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val repository: RinconSurRepository,
    private val preferencesManager: UserPreferencesManager? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _accesos = MutableStateFlow<List<Acceso>>(emptyList())
    val accesos: StateFlow<List<Acceso>> = _accesos.asStateFlow()

    private val _estadisticas = MutableStateFlow(Estadisticas())
    val estadisticas: StateFlow<Estadisticas> = _estadisticas.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _estadoConexion = MutableStateFlow("Sin verificar")
    val estadoConexion: StateFlow<String> = _estadoConexion.asStateFlow()

    init {
        // Recupera la sesión guardada en DataStore (nombre y correo del operador)
        preferencesManager?.let { prefs ->
            viewModelScope.launch {
                prefs.userNameFlow.collect { name ->
                    _uiState.update { it.copy(currentUser = name) }
                }
            }
            viewModelScope.launch {
                prefs.userEmailFlow.collect { email ->
                    _uiState.update { it.copy(currentEmail = email) }
                }
            }
        }
    }

    // ----------------------------- Formulario -----------------------------

    fun onAccesoChanged(accesoId: Int) {
        _uiState.update { it.copy(accesoSeleccionado = accesoId) }
    }

    fun onDireccionChanged(esIngreso: Boolean) {
        _uiState.update { it.copy(esIngreso = esIngreso) }
    }

    fun onTipoClienteChanged(esComprador: Boolean) {
        _uiState.update { it.copy(esComprador = esComprador) }
    }

    fun onRangoEtarioChanged(rango: String) {
        _uiState.update { it.copy(rangoEtario = rango) }
    }

    fun onGeneroChanged(genero: String) {
        _uiState.update { it.copy(genero = genero) }
    }

    fun onAcompanantesChanged(delta: Int) {
        _uiState.update {
            val nuevoValor = (it.numeroAcompanantes + delta).coerceAtLeast(0)
            it.copy(numeroAcompanantes = nuevoValor)
        }
    }

    fun onObservacionesChanged(texto: String) {
        _uiState.update { it.copy(observaciones = texto) }
    }

    // ------------------------------- Sesión --------------------------------

    /** Se llama después de un login/registro exitoso con los datos que devolvió el backend. */
    fun setUserProfile(name: String, email: String, userId: Long? = null) {
        _uiState.update {
            it.copy(
                currentUser = name.ifBlank { "Operador Rincón Sur" },
                currentEmail = email.ifBlank { "operador@rinconsur.cl" },
                currentUserId = userId
            )
        }
        preferencesManager?.let { prefs ->
            viewModelScope.launch { prefs.saveUserSession(name, email) }
        }
    }

    // ------------------------- Llamadas a la API ---------------------------

    /** GET /api/accesos -> llena la lista del Historial. */
    fun cargarAccesos() {
        viewModelScope.launch {
            _cargando.value = true
            repository.getAccesos()
                .onSuccess { lista -> _accesos.value = lista }
                .onFailure { e -> mostrarError(e) }
            _cargando.value = false
        }
    }

    /** GET /api/accesos/estadisticas -> tarjetas del Dashboard. */
    fun cargarEstadisticas() {
        viewModelScope.launch {
            _cargando.value = true
            repository.getEstadisticas()
                .onSuccess { stats -> _estadisticas.value = stats }
                .onFailure { e -> mostrarError(e) }
            _cargando.value = false
        }
    }

    /** POST /api/accesos -> guarda la muestra del formulario y lo limpia. */
    fun guardarRegistro() {
        if (_uiState.value.isGuardando) return // evita doble toque en el botón

        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true, error = null) }
            val estado = _uiState.value

            val nuevo = Acceso(
                accesoId = estado.accesoSeleccionado,
                esIngreso = estado.esIngreso,
                esComprador = estado.esComprador,
                rangoEtario = estado.rangoEtario,
                genero = estado.genero,
                numeroAcompanantes = estado.numeroAcompanantes,
                observaciones = estado.observaciones.ifBlank { null },
                timestamp = System.currentTimeMillis(),
                usuarioId = estado.currentUserId
            )

            repository.crearAcceso(nuevo)
                .onSuccess { guardado ->
                    // Se agrega al inicio de la lista local para no volver a pedirla completa
                    _accesos.update { listOf(guardado) + it }
                    _uiState.update {
                        it.copy(
                            isGuardando = false,
                            numeroAcompanantes = 0,
                            observaciones = "",
                            mensajeExito = "Muestra guardada en el servidor correctamente"
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isGuardando = false, error = e.message ?: "No se pudo guardar") }
                }
        }
    }

    /** PUT /api/accesos/{id} -> edición desde el Historial. */
    fun updateAccess(access: Acceso) {
        viewModelScope.launch {
            repository.actualizarAcceso(access)
                .onSuccess { actualizado ->
                    _accesos.update { lista -> lista.map { if (it.id == actualizado.id) actualizado else it } }
                    _uiState.update { it.copy(mensajeExito = "Registro actualizado") }
                }
                .onFailure { e -> mostrarError(e) }
        }
    }

    /** DELETE /api/accesos/{id} -> elimina desde el Historial. */
    fun eliminarAcceso(id: Long) {
        viewModelScope.launch {
            repository.eliminarAcceso(id)
                .onSuccess {
                    _accesos.update { lista -> lista.filterNot { it.id == id } }
                    _uiState.update { it.copy(mensajeExito = "Registro eliminado") }
                }
                .onFailure { e -> mostrarError(e) }
        }
    }

    /** GET /api/health -> prueba la conexión con el backend y con Supabase. */
    fun probarConexion() {
        viewModelScope.launch {
            _estadoConexion.value = "Verificando..."
            repository.health()
                .onSuccess { h ->
                    _estadoConexion.value = "Backend ${h.status ?: "?"} · BD ${h.baseDatos ?: "?"} · ${h.totalRegistros ?: 0} registros"
                }
                .onFailure { e ->
                    _estadoConexion.value = "Sin conexión: ${e.message}"
                }
        }
    }

    // ------------------------------ Mensajes -------------------------------

    private fun mostrarError(e: Throwable) {
        _uiState.update { it.copy(error = e.message ?: "Error de comunicación con el servidor") }
    }

    fun clearMensaje() {
        _uiState.update { it.copy(mensajeExito = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
