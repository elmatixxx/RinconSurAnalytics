package cl.duocuc.rinconsuranalytics.model

/** Estado del formulario de registro de muestras. */
data class RegisterUiState(
    val accesoSeleccionado: Int = 2,
    val esIngreso: Boolean = true,
    val esComprador: Boolean = false,
    val rangoEtario: String = "Joven (<25)",
    val genero: String = "Hombre",
    val numeroAcompanantes: Int = 0,
    val observaciones: String = "",
    val errorObservaciones: String? = null,
    val isGuardando: Boolean = false
)
