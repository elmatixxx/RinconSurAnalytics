/**
 * ===================================================================================
 * INTERFAZ: OpenMeteoApi (Retrofit - API EXTERNA)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Endpoint de la API pública Open-Meteo. Es independiente del backend propio:
 * tiene su propia URL base y su propio cliente Retrofit (ClimaRetrofitClient),
 * así no interfiere con los microservicios ni con los datos de la app.
 *
 * Petición resultante (ejemplo):
 * GET https://api.open-meteo.com/v1/forecast?latitude=-33.366&longitude=-70.678
 *     &current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m
 *     &timezone=America/Santiago
 *
 * Cada @Query agrega un parámetro "?clave=valor" a la URL.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.model.ClimaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getClimaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = VARIABLES_ACTUALES,
        @Query("timezone") zonaHoraria: String = "America/Santiago"
    ): Response<ClimaResponse>

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val VARIABLES_ACTUALES = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"

        /** Coordenadas aproximadas de Mall Plaza Norte (Huechuraba, Santiago). */
        const val LAT_PLAZA_NORTE = -33.366
        const val LON_PLAZA_NORTE = -70.678
    }
}
