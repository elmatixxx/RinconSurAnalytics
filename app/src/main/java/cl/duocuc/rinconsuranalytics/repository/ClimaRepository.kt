/**
 * ===================================================================================
 * INTERFAZ + CLASE: ClimaRepository / ClimaRepositoryImpl (API EXTERNA)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Capa de datos de la API externa Open-Meteo, separada del repositorio del backend
 * propio (RinconSurRepository) para no mezclar responsabilidades.
 * Devuelve Result<ClimaActual> igual que el resto de la app.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.OpenMeteoApi
import cl.duocuc.rinconsuranalytics.model.ClimaActual
import java.io.IOException

interface ClimaRepository {
    suspend fun getClimaActual(latitud: Double, longitud: Double): Result<ClimaActual>
}

class ClimaRepositoryImpl(
    private val api: OpenMeteoApi
) : ClimaRepository {

    override suspend fun getClimaActual(latitud: Double, longitud: Double): Result<ClimaActual> {
        return try {
            val response = api.getClimaActual(latitud, longitud)
            val actual = response.body()?.actual
            when {
                response.isSuccessful && actual != null -> Result.success(actual)
                response.isSuccessful -> Result.failure(ApiException(response.code(), "La API de clima no envió datos"))
                else -> Result.failure(ApiException(response.code(), "API de clima no disponible (HTTP ${response.code()})"))
            }
        } catch (e: IOException) {
            Result.failure(IOException("Sin conexión a la API de clima", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
