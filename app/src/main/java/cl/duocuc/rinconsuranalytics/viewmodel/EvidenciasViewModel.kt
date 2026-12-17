package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duocuc.rinconsuranalytics.data.local.Evidencia
import cl.duocuc.rinconsuranalytics.repository.EvidenciasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Fotos tomadas con la cámara en cada acceso. */
class EvidenciasViewModel(private val repository: EvidenciasRepository) : BaseViewModel() {

    fun evidencias(accesoId: Int): Flow<List<Evidencia>> = repository.observar(accesoId)

    fun fotoTomada(accesoId: Int, ruta: String) {
        viewModelScope.launch {
            repository.agregar(accesoId, ruta)
            avisar("Foto guardada en el teléfono")
        }
    }

    fun fotoFallida() = avisarError(IllegalStateException("No se pudo tomar la foto"))

    fun eliminar(evidencia: Evidencia) {
        viewModelScope.launch {
            repository.eliminar(evidencia)
            avisar("Foto eliminada")
        }
    }
}
