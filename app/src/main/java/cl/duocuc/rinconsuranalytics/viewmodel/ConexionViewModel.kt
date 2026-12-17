package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.repository.AccesosRepository
import cl.duocuc.rinconsuranalytics.repository.UsuariosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoServicio(val detalle: String, val conectado: Boolean)

data class ConexionUiState(
    val verificando: Boolean = false,
    val accesos: EstadoServicio = SIN_VERIFICAR,
    val usuarios: EstadoServicio = SIN_VERIFICAR
) {
    private companion object {
        val SIN_VERIFICAR = EstadoServicio("Sin verificar", conectado = false)
    }
}

/** Revisa si los dos microservicios y su base de datos responden. */
class ConexionViewModel(
    private val accesosRepository: AccesosRepository,
    private val usuariosRepository: UsuariosRepository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ConexionUiState())
    val uiState: StateFlow<ConexionUiState> = _uiState.asStateFlow()

    fun probar() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(verificando = true)
            _uiState.value = ConexionUiState(
                accesos = describir(accesosRepository.health()),
                usuarios = describir(usuariosRepository.health())
            )
        }
    }

    private fun describir(resultado: Result<HealthResponse>) = resultado.fold(
        onSuccess = { EstadoServicio("BD ${it.baseDatos} · ${it.totalRegistros ?: 0} registros", conectado = true) },
        onFailure = { EstadoServicio(it.message ?: "Sin respuesta", conectado = false) }
    )
}
