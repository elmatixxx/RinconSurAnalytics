package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.model.Analitica
import cl.duocuc.rinconsuranalytics.repository.AccesosRepository
import cl.duocuc.rinconsuranalytics.util.Textos
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnaliticaUiState(
    val cargando: Boolean = false,
    val dias: Int = 7,
    val accesoId: Int? = null,
    val datos: Analitica? = null,
    val hallazgo: String = ""
)

/** Indicadores por período, de toda la tienda o de un acceso. */
class AnaliticaViewModel(private val repository: AccesosRepository) : BaseViewModel() {

    private val _uiState = MutableStateFlow(AnaliticaUiState())
    val uiState: StateFlow<AnaliticaUiState> = _uiState.asStateFlow()

    private var carga: Job? = null

    fun cargar(dias: Int, accesoId: Int? = null) {
        carga?.cancel() // si se cambia rápido de período, solo importa la última consulta
        carga = viewModelScope.launch {
            _uiState.update {
                // no dejar a la vista los datos de otro acceso mientras llegan los nuevos
                val datos = if (it.accesoId == accesoId) it.datos else null
                it.copy(cargando = true, dias = dias, accesoId = accesoId, datos = datos)
            }
            repository.getAnalitica(dias, accesoId)
                .onSuccess { datos -> _uiState.update { it.copy(datos = datos, hallazgo = Textos.hallazgo(datos)) } }
                .onFailure { avisarError(it) }
            _uiState.update { it.copy(cargando = false) }
        }
    }
}
