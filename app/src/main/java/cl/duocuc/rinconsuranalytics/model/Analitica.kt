package cl.duocuc.rinconsuranalytics.model

import cl.duocuc.rinconsuranalytics.util.porcentaje

/** Respuesta de GET /api/accesos/analitica. */
data class Analitica(
    val total: Long = 0,
    val transito: Long = 0,
    val compradores: Long = 0,
    val porHora: List<Tramo> = emptyList(),
    val porRangoEtario: List<Tramo> = emptyList()
) {
    val porcentajeCompra: Int
        get() = porcentaje(compradores, total)
}

data class Tramo(val etiqueta: String, val total: Long)
