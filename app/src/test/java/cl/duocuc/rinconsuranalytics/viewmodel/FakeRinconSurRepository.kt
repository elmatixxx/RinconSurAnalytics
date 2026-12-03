package cl.duocuc.rinconsuranalytics.viewmodel

import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.repository.ApiException
import cl.duocuc.rinconsuranalytics.repository.RinconSurRepository
import java.io.IOException

/**
 * Repositorio FALSO para las pruebas de los ViewModels.
 * Guarda los datos en memoria (sin Retrofit ni red) y permite simular fallas
 * con `simularSinConexion`. También registra qué se llamó para verificarlo en el test.
 */
class FakeRinconSurRepository : RinconSurRepository {

    val accesosEnServidor = mutableListOf<Acceso>()
    var simularSinConexion = false
    var ultimoAccesoCreado: Acceso? = null
    var llamadasLogin = 0

    private var siguienteId = 1L

    private fun <T> sinConexion(): Result<T> =
        Result.failure(IOException("No se pudo conectar con el servidor"))

    override suspend fun getAccesos(esComprador: Boolean?): Result<List<Acceso>> {
        if (simularSinConexion) return sinConexion()
        return Result.success(accesosEnServidor.filter { esComprador == null || it.esComprador == esComprador })
    }

    override suspend fun crearAcceso(acceso: Acceso): Result<Acceso> {
        if (simularSinConexion) return sinConexion()
        val guardado = acceso.copy(id = siguienteId++)
        accesosEnServidor.add(guardado)
        ultimoAccesoCreado = acceso
        return Result.success(guardado)
    }

    override suspend fun actualizarAcceso(acceso: Acceso): Result<Acceso> {
        if (simularSinConexion) return sinConexion()
        val index = accesosEnServidor.indexOfFirst { it.id == acceso.id }
        if (index == -1) return Result.failure(ApiException(404, "Registro de acceso no encontrado"))
        accesosEnServidor[index] = acceso
        return Result.success(acceso)
    }

    override suspend fun eliminarAcceso(id: Long): Result<Unit> {
        if (simularSinConexion) return sinConexion()
        accesosEnServidor.removeAll { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun getEstadisticas(): Result<Estadisticas> {
        if (simularSinConexion) return sinConexion()
        val compradores = accesosEnServidor.count { it.esComprador }.toLong()
        val total = accesosEnServidor.size.toLong()
        return Result.success(Estadisticas(total = total, compradores = compradores, transito = total - compradores))
    }

    override suspend fun login(email: String, password: String): Result<Usuario> {
        llamadasLogin++
        if (simularSinConexion) return sinConexion()
        return if (email == "admin@rinconsur.cl" && password == "admin123") {
            Result.success(Usuario(id = 1, nombre = "Administrador", email = email, tipoUsuarioId = 1))
        } else {
            Result.failure(ApiException(401, "Email o contraseña incorrectos"))
        }
    }

    override suspend fun registrarUsuario(nombre: String, email: String, password: String): Result<Usuario> {
        if (simularSinConexion) return sinConexion()
        if (email == "admin@rinconsur.cl") return Result.failure(ApiException(409, "El email ya está registrado"))
        return Result.success(Usuario(id = 2, nombre = nombre, email = email, tipoUsuarioId = 2))
    }

    override suspend fun health(): Result<HealthResponse> {
        if (simularSinConexion) return sinConexion()
        return Result.success(HealthResponse("UP", "CONECTADA", accesosEnServidor.size.toLong()))
    }
}
