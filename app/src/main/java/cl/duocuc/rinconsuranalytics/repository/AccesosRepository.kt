package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.local.MuestraPendiente
import cl.duocuc.rinconsuranalytics.data.local.MuestraPendienteDao
import cl.duocuc.rinconsuranalytics.data.remote.AccesosApi
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Analitica
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.ResultadoGuardado
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.util.UUID

interface AccesosRepository {
    suspend fun getAccesos(): Result<List<Acceso>>
    suspend fun crear(acceso: Acceso, usuarioId: Long): Result<ResultadoGuardado>
    suspend fun actualizar(acceso: Acceso): Result<Acceso>
    suspend fun eliminar(id: Long): Result<Unit>
    suspend fun getEstadisticas(): Result<Estadisticas>
    suspend fun getAnalitica(dias: Int, accesoId: Int? = null): Result<Analitica>
    suspend fun health(): Result<HealthResponse>

    fun pendientes(usuarioId: Long): Flow<List<MuestraPendiente>>
    /** Envía lo pendiente y devuelve cuántas muestras se subieron. */
    suspend fun sincronizar(usuarioId: Long): Result<Int>
    suspend fun descartarPendiente(muestra: MuestraPendiente)
}

/** Une el microservicio (datos compartidos) con Room (muestras que aún no se pudieron enviar). */
class AccesosRepositoryImpl(
    private val api: AccesosApi,
    private val pendientes: MuestraPendienteDao
) : BaseRepository(), AccesosRepository {

    override suspend fun getAccesos() = llamar { api.getAccesos() }

    override suspend fun crear(acceso: Acceso, usuarioId: Long): Result<ResultadoGuardado> {
        val muestra = acceso.copy(
            codigoCliente = UUID.randomUUID().toString(),
            timestamp = acceso.timestamp ?: System.currentTimeMillis()
        )
        val respuesta = llamar { api.crearAcceso(muestra) }
        // Sin conexión no se pierde la muestra: queda en Room. Si el servidor la rechazó, se informa.
        if (respuesta.exceptionOrNull() is IOException) {
            pendientes.insertar(muestra.aPendiente(usuarioId))
            return Result.success(ResultadoGuardado.EnDispositivo)
        }
        return respuesta.map { ResultadoGuardado.EnServidor(it) }
    }

    override suspend fun actualizar(acceso: Acceso): Result<Acceso> {
        val id = acceso.id ?: return Result.failure(IllegalArgumentException("El registro no tiene id"))
        return llamar { api.actualizarAcceso(id, acceso) }
    }

    override suspend fun eliminar(id: Long) = llamarSinRespuesta { api.eliminarAcceso(id) }

    override suspend fun getEstadisticas() = llamar { api.getEstadisticas() }

    override suspend fun getAnalitica(dias: Int, accesoId: Int?) = llamar { api.getAnalitica(dias, accesoId) }

    override suspend fun health() = llamar { api.health() }

    override fun pendientes(usuarioId: Long) = pendientes.observar(usuarioId)

    override suspend fun sincronizar(usuarioId: Long): Result<Int> {
        var enviadas = 0
        for (muestra in pendientes.listar(usuarioId)) {
            val error = llamar { api.crearAcceso(muestra.aAcceso()) }.exceptionOrNull()
            when {
                error == null -> {
                    pendientes.eliminar(muestra)
                    enviadas++
                }
                error is IOException -> return Result.failure(error) // sigue sin conexión, no insistir
                else -> pendientes.actualizar(muestra.copy(ultimoError = error.message))
            }
        }
        return Result.success(enviadas)
    }

    override suspend fun descartarPendiente(muestra: MuestraPendiente) = pendientes.eliminar(muestra)

    private fun Acceso.aPendiente(usuarioId: Long) = MuestraPendiente(
        codigoCliente = requireNotNull(codigoCliente),
        usuarioId = usuarioId,
        accesoId = accesoId,
        esIngreso = esIngreso,
        esComprador = esComprador,
        rangoEtario = rangoEtario,
        genero = genero,
        numeroAcompanantes = numeroAcompanantes,
        observaciones = observaciones,
        timestamp = requireNotNull(timestamp)
    )
}
