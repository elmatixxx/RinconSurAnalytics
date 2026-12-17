package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.data.local.MuestraPendiente
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.RegisterUiState
import cl.duocuc.rinconsuranalytics.model.ResultadoGuardado
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.repository.AccesosRepository
import cl.duocuc.rinconsuranalytics.util.Validaciones
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Muestras: formulario de registro, historial, pendientes de envío y totales del Dashboard. */
class RegisterViewModel(
    private val repository: AccesosRepository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _accesos = MutableStateFlow<List<Acceso>>(emptyList())
    val accesos: StateFlow<List<Acceso>> = _accesos.asStateFlow()

    private val _estadisticas = MutableStateFlow(Estadisticas())
    val estadisticas: StateFlow<Estadisticas> = _estadisticas.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val usuario = MutableStateFlow<Usuario?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val pendientes: StateFlow<List<MuestraPendiente>> = usuario
        .flatMapLatest { u -> u?.id?.let { repository.pendientes(it) } ?: flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Al cambiar de usuario se borra lo que dejó el anterior en memoria. */
    fun setUsuario(nuevo: Usuario?) {
        if (nuevo?.id != usuario.value?.id) {
            _uiState.value = RegisterUiState()
            _accesos.value = emptyList()
            _estadisticas.value = Estadisticas()
        }
        usuario.value = nuevo
    }

    // ----------------------------- Formulario -----------------------------

    fun onAccesoChanged(accesoId: Int) = _uiState.update { it.copy(accesoSeleccionado = accesoId) }

    fun onDireccionChanged(esIngreso: Boolean) = _uiState.update { it.copy(esIngreso = esIngreso) }

    fun onTipoClienteChanged(esComprador: Boolean) = _uiState.update { it.copy(esComprador = esComprador) }

    fun onRangoEtarioChanged(rango: String) = _uiState.update { it.copy(rangoEtario = rango) }

    fun onGeneroChanged(genero: String) = _uiState.update { it.copy(genero = genero) }

    fun onAcompanantesChanged(delta: Int) = _uiState.update {
        it.copy(numeroAcompanantes = (it.numeroAcompanantes + delta).coerceIn(0, Validaciones.MAX_ACOMPANANTES))
    }

    fun onObservacionesChanged(texto: String) = _uiState.update {
        it.copy(observaciones = texto, errorObservaciones = Validaciones.validarObservaciones(texto))
    }

    fun guardarRegistro() {
        val estado = _uiState.value
        val autor = usuario.value ?: return
        val usuarioId = autor.id ?: return
        if (estado.isGuardando || estado.errorObservaciones != null) return
        if (!autor.rol.puedeRegistrar) {
            avisarError(IllegalStateException("Tu rol no permite registrar muestras"))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true) }
            val nuevo = Acceso(
                accesoId = estado.accesoSeleccionado,
                esIngreso = estado.esIngreso,
                esComprador = estado.esComprador,
                rangoEtario = estado.rangoEtario,
                genero = estado.genero,
                numeroAcompanantes = estado.numeroAcompanantes,
                observaciones = estado.observaciones.ifBlank { null }
            )
            repository.crear(nuevo, usuarioId)
                .onSuccess { resultado ->
                    when (resultado) {
                        is ResultadoGuardado.EnServidor -> {
                            _accesos.update { listOf(resultado.acceso) + it }
                            avisar("Muestra guardada en el servidor")
                        }
                        ResultadoGuardado.EnDispositivo ->
                            avisar("Sin conexión: la muestra quedó guardada en el teléfono")
                    }
                    _uiState.update { it.copy(numeroAcompanantes = 0, observaciones = "") }
                }
                .onFailure { avisarError(it) }
            _uiState.update { it.copy(isGuardando = false) }
        }
    }

    // ------------------------------ Historial ------------------------------

    /** Envía primero lo pendiente para que el historial ya lo incluya. */
    fun cargarAccesos() = conCarga {
        val enviadas = usuario.value?.id?.let { repository.sincronizar(it).getOrDefault(0) } ?: 0
        if (enviadas > 0) avisar("Se enviaron $enviadas muestras pendientes")
        repository.getAccesos()
            .onSuccess { _accesos.value = it }
            .onFailure { avisarError(it) }
    }

    fun cargarEstadisticas() = conCarga {
        repository.getEstadisticas()
            .onSuccess { _estadisticas.value = it }
            .onFailure { avisarError(it) }
    }

    fun updateAccess(access: Acceso) {
        viewModelScope.launch {
            repository.actualizar(access)
                .onSuccess { actualizado ->
                    _accesos.update { lista -> lista.map { if (it.id == actualizado.id) actualizado else it } }
                    avisar("Registro actualizado")
                }
                .onFailure { avisarError(it) }
        }
    }

    fun eliminarAcceso(id: Long) {
        viewModelScope.launch {
            repository.eliminar(id)
                .onSuccess {
                    _accesos.update { lista -> lista.filterNot { it.id == id } }
                    avisar("Registro eliminado")
                }
                .onFailure { avisarError(it) }
        }
    }

    fun descartarPendiente(muestra: MuestraPendiente) {
        viewModelScope.launch {
            repository.descartarPendiente(muestra)
            avisar("Muestra pendiente descartada")
        }
    }

    private fun conCarga(accion: suspend () -> Unit) {
        viewModelScope.launch {
            _cargando.value = true
            accion()
            _cargando.value = false
        }
    }
}
