/**
 * ===================================================================================
 * CLASE VIEWMODEL: ClimaViewModel (API EXTERNA)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Obtiene el clima actual de Plaza Norte desde Open-Meteo (vía ClimaRepository + Retrofit)
 * y lo expone en un StateFlow para la tarjeta "Clima en Plaza Norte" del Dashboard.
 * Un fallo de esta API solo afecta a la tarjeta: el resto de la app sigue funcionando.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.data.remote.OpenMeteoApi
import cl.duocuc.rinconsuranalytics.model.ClimaActual
import cl.duocuc.rinconsuranalytics.repository.ClimaRepository
import cl.duocuc.rinconsuranalytics.util.CodigoClima
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaUiState(
    val isLoading: Boolean = false,
    val clima: ClimaActual? = null,
    val descripcion: String = "",
    val recomendacion: String = "",
    val error: String? = null
)

class ClimaViewModel(
    private val repository: ClimaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClimaUiState())
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    fun cargarClima(
        latitud: Double = OpenMeteoApi.LAT_PLAZA_NORTE,
        longitud: Double = OpenMeteoApi.LON_PLAZA_NORTE
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getClimaActual(latitud, longitud)
                .onSuccess { clima ->
                    _uiState.value = ClimaUiState(
                        clima = clima,
                        descripcion = CodigoClima.descripcion(clima.codigoClima),
                        recomendacion = CodigoClima.recomendacion(clima.codigoClima, clima.temperatura)
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message ?: "Error al obtener el clima")
                }
        }
    }
}
