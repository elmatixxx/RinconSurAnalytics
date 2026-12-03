/**
 * ===================================================================================
 * OBJETO: CodigoClima
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Traduce el "weather_code" (estándar WMO) que entrega Open-Meteo a un texto en
 * español, y genera una recomendación operativa para el conteo de accesos:
 * el clima influye en el flujo de personas que entra a la tienda.
 * Funciones puras -> probadas en CodigoClimaTest.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.util

object CodigoClima {

    fun descripcion(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        51, 53, 55, 56, 57 -> "Llovizna"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Lluvia"
        71, 73, 75, 77, 85, 86 -> "Nieve"
        95, 96, 99 -> "Tormenta"
        else -> "Desconocido"
    }

    /** true si el código corresponde a precipitación (llovizna, lluvia, nieve o tormenta). */
    fun hayPrecipitacion(codigo: Int): Boolean = codigo in 51..99

    /** Sugerencia para el operador según el clima actual. */
    fun recomendacion(codigo: Int, temperatura: Double): String = when {
        hayPrecipitacion(codigo) -> "Precipitaciones: se espera mayor ingreso al mall y más tránsito interno."
        temperatura >= 30 -> "Calor intenso: el público busca espacios cerrados, reforzar conteo en accesos."
        temperatura <= 8 -> "Frío: menor flujo peatonal exterior, priorizar Acceso 1 (conexión mall)."
        else -> "Clima estable: flujo normal esperado en todos los accesos."
    }
}
