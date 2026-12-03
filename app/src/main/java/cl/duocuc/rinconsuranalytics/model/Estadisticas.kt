/**
 * ===================================================================================
 * CLASE MODEL: Estadisticas
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Respuesta de GET /api/accesos/estadisticas. Alimenta las tarjetas del Dashboard
 * (flujo total, % tránsito, conversión y estado por cada acceso).
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.model

data class Estadisticas(
    val total: Long = 0,
    val transito: Long = 0,
    val compradores: Long = 0,
    val porcentajeTransito: Double = 0.0,
    val porAcceso: List<AccesoStat> = emptyList()
) {
    /** % de conversión (compradores sobre el total), con 1 decimal. */
    val porcentajeConversion: Double
        get() = if (total == 0L) 0.0 else Math.round(compradores * 1000.0 / total) / 10.0
}

data class AccesoStat(
    val accesoId: Int,
    val total: Long,
    val transito: Long,
    val compradores: Long
) {
    /** Proporción de tránsito 0f..1f para la barra de progreso. */
    val proporcionTransito: Float
        get() = if (total == 0L) 0f else transito.toFloat() / total
}

/** Respuesta de GET /api/health. */
data class HealthResponse(
    val status: String? = null,
    val baseDatos: String? = null,
    val totalRegistros: Long? = null
)

/** Formato de error que devuelve el GlobalExceptionHandler del backend. */
data class ApiError(
    val status: Int? = null,
    val message: String? = null,
    val errors: Map<String, String>? = null
)
