package cl.duocuc.rinconsuranalytics.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Mensaje(val texto: String, val esError: Boolean)

/** Avisos al usuario compartidos por todos los ViewModel. La pantalla los muestra en un Snackbar. */
abstract class BaseViewModel : ViewModel() {

    private val _mensaje = MutableStateFlow<Mensaje?>(null)
    val mensaje: StateFlow<Mensaje?> = _mensaje.asStateFlow()

    protected fun avisar(texto: String) {
        _mensaje.value = Mensaje(texto, esError = false)
    }

    protected fun avisarError(e: Throwable) {
        _mensaje.value = Mensaje(e.message ?: "Ocurrió un error inesperado", esError = true)
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}
