package cl.duocuc.rinconsuranalytics.util

import cl.duocuc.rinconsuranalytics.model.Analitica

object Textos {

    fun nombreAcceso(id: Int): String = when (id) {
        1 -> "Acceso 1: Conexión Mall"
        2 -> "Acceso 2: Tienda Vecina"
        else -> "Acceso $id"
    }

    /** Frase con lo más relevante del período, calculada desde los datos reales. */
    fun hallazgo(datos: Analitica): String {
        val horaPunta = datos.porHora.maxByOrNull { it.total }
            ?: return "Todavía no hay muestras en este período."
        val porcentaje = porcentaje(horaPunta.total, datos.total)
        val publico = datos.porRangoEtario.maxByOrNull { it.total }
            ?.let { " El público que más pasa es ${it.etiqueta}." }.orEmpty()
        return "La hora con más movimiento es ${horaPunta.etiqueta}, con $porcentaje% de las muestras.$publico"
    }
}

/** Porcentaje entero, redondeado igual en todas las pantallas. */
fun porcentaje(parte: Long, total: Long): Int =
    if (total == 0L) 0 else Math.round(parte * 100.0 / total).toInt()
