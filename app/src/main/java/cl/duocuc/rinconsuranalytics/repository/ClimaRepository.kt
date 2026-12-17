package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.OpenMeteoApi
import cl.duocuc.rinconsuranalytics.model.ClimaActual
import retrofit2.Response

/** Clima desde la API externa Open-Meteo. */
interface ClimaRepository {
    suspend fun getClimaActual(latitud: Double, longitud: Double): Result<ClimaActual>
}

class ClimaRepositoryImpl(private val api: OpenMeteoApi) : BaseRepository(), ClimaRepository {

    override val mensajeSinConexion = "Sin conexión a la API de clima"

    override fun mensajeHttp(response: Response<*>) = "API de clima no disponible (HTTP ${response.code()})"

    override suspend fun getClimaActual(latitud: Double, longitud: Double): Result<ClimaActual> =
        llamar { api.getClimaActual(latitud, longitud) }.mapCatching {
            it.actual ?: throw ApiException(200, "La API de clima no envió datos")
        }
}
