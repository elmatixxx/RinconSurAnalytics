/**
 * ===================================================================================
 * CLASES MODEL: Clima (API EXTERNA Open-Meteo)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Modelos de la respuesta de la API pública Open-Meteo (https://open-meteo.com),
 * que entrega el clima actual de una coordenada sin necesidad de API key.
 *
 * Ejemplo de JSON recibido:
 * { "current": { "time": "2026-12-03T14:00", "temperature_2m": 24.3,
 *                "relative_humidity_2m": 35, "weather_code": 1, "wind_speed_10m": 9.4 } }
 *
 * @SerializedName indica a Gson el nombre REAL del campo en el JSON, porque la API usa
 * snake_case (temperature_2m) y en Kotlin usamos camelCase (temperatura).
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.model

import com.google.gson.annotations.SerializedName

/** Respuesta completa de GET /v1/forecast */
data class ClimaResponse(
    @SerializedName("latitude") val latitud: Double? = null,
    @SerializedName("longitude") val longitud: Double? = null,
    @SerializedName("timezone") val zonaHoraria: String? = null,
    @SerializedName("current") val actual: ClimaActual? = null
)

/** Bloque "current" con las variables pedidas en el parámetro `current` */
data class ClimaActual(
    @SerializedName("time") val hora: String? = null,
    @SerializedName("temperature_2m") val temperatura: Double = 0.0,
    @SerializedName("relative_humidity_2m") val humedad: Int = 0,
    @SerializedName("weather_code") val codigoClima: Int = 0,
    @SerializedName("wind_speed_10m") val viento: Double = 0.0
)
