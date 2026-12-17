package cl.duocuc.rinconsuranalytics.fakes

import cl.duocuc.rinconsuranalytics.data.datastore.SesionStore
import cl.duocuc.rinconsuranalytics.data.local.Evidencia
import cl.duocuc.rinconsuranalytics.data.local.EvidenciaDao
import cl.duocuc.rinconsuranalytics.data.local.MuestraPendiente
import cl.duocuc.rinconsuranalytics.data.local.MuestraPendienteDao
import cl.duocuc.rinconsuranalytics.model.*
import cl.duocuc.rinconsuranalytics.repository.AccesosRepository
import cl.duocuc.rinconsuranalytics.repository.ApiException
import cl.duocuc.rinconsuranalytics.repository.UsuariosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.io.IOException

// Dobles de prueba: guardan todo en memoria, sin red ni Android.

private fun <T> sinConexion(): Result<T> = Result.failure(IOException("Sin conexión"))

class FakeSesionStore(var guardada: Sesion? = null) : SesionStore {
    override var token: String? = null
    override suspend fun leerGuardada() = guardada
    override suspend fun abrir(sesion: Sesion) {
        token = sesion.token
        guardada = sesion
    }
    override suspend fun cerrar() {
        token = null
        guardada = null
    }
}

class FakePendientesDao : MuestraPendienteDao {
    val filas = MutableStateFlow<List<MuestraPendiente>>(emptyList())
    override suspend fun insertar(muestra: MuestraPendiente) { filas.value += muestra }
    override fun observar(usuarioId: Long) = filas.map { l -> l.filter { it.usuarioId == usuarioId } }
    override suspend fun listar(usuarioId: Long) = filas.value.filter { it.usuarioId == usuarioId }
    override suspend fun actualizar(muestra: MuestraPendiente) {
        filas.value = filas.value.map { if (it.codigoCliente == muestra.codigoCliente) muestra else it }
    }
    override suspend fun eliminar(muestra: MuestraPendiente) {
        filas.value = filas.value.filterNot { it.codigoCliente == muestra.codigoCliente }
    }
}

class FakeEvidenciaDao : EvidenciaDao {
    val filas = MutableStateFlow<List<Evidencia>>(emptyList())
    override suspend fun insertar(evidencia: Evidencia) { filas.value += evidencia }
    override fun observar(accesoId: Int) = filas.map { l -> l.filter { it.accesoId == accesoId } }
    override suspend fun eliminar(evidencia: Evidencia) { filas.value -= evidencia }
}

class FakeAccesosRepository : AccesosRepository {
    val servidor = mutableListOf<Acceso>()
    val pendientes = MutableStateFlow<List<MuestraPendiente>>(emptyList())
    var conectado = true
    var rechazo: ApiException? = null
    var ultimaConsulta: Pair<Int, Int?>? = null
    var analitica = Analitica()

    private fun <T> responder(valor: () -> T): Result<T> = when {
        !conectado -> sinConexion()
        rechazo != null -> Result.failure(rechazo!!)
        else -> Result.success(valor())
    }

    override suspend fun getAccesos() = responder { servidor.toList() }

    override suspend fun crear(acceso: Acceso, usuarioId: Long): Result<ResultadoGuardado> {
        if (!conectado) {
            pendientes.value += pendiente("p${pendientes.value.size}", usuarioId)
            return Result.success(ResultadoGuardado.EnDispositivo)
        }
        return responder {
            val guardado = acceso.copy(id = servidor.size + 1L, usuarioId = usuarioId)
            servidor.add(guardado)
            ResultadoGuardado.EnServidor(guardado)
        }
    }

    override suspend fun actualizar(acceso: Acceso) = responder {
        servidor.replaceAll { if (it.id == acceso.id) acceso else it }
        acceso
    }

    override suspend fun eliminar(id: Long) = responder { servidor.removeAll { it.id == id }; Unit }

    override suspend fun getEstadisticas() = responder {
        val compras = servidor.count { it.esComprador }.toLong()
        Estadisticas(total = servidor.size.toLong(), compradores = compras, transito = servidor.size - compras)
    }

    override suspend fun getAnalitica(dias: Int, accesoId: Int?): Result<Analitica> {
        ultimaConsulta = dias to accesoId
        return responder { analitica }
    }

    override suspend fun health() = responder { HealthResponse("UP", "CONECTADA", servidor.size.toLong()) }

    override fun pendientes(usuarioId: Long) = pendientes.map { l -> l.filter { it.usuarioId == usuarioId } }

    override suspend fun sincronizar(usuarioId: Long) = responder {
        val propias = pendientes.value.filter { it.usuarioId == usuarioId }
        propias.forEach { servidor.add(it.aAcceso().copy(id = servidor.size + 1L)) }
        pendientes.value -= propias.toSet()
        propias.size
    }

    override suspend fun descartarPendiente(muestra: MuestraPendiente) { pendientes.value -= muestra }
}

fun pendiente(codigo: String, usuarioId: Long = 2) = MuestraPendiente(
    codigoCliente = codigo, usuarioId = usuarioId, accesoId = 1, esIngreso = true, esComprador = false,
    rangoEtario = null, genero = null, numeroAcompanantes = 0, observaciones = null, timestamp = 1000
)

class FakeUsuariosRepository : UsuariosRepository {
    val admin = Usuario(1, "Administrador", "admin@rinconsur.cl", Administrador.id)
    val usuarios = mutableListOf(admin, Usuario(2, "Operador", "operador@rinconsur.cl", Operador.id))
    var error: Exception? = null
    var llamadas = 0
    var ultimoPerfil: PerfilRequest? = null
    var ultimaPeticionAdmin: UsuarioAdminRequest? = null

    private fun <T> responder(valor: () -> T): Result<T> {
        llamadas++
        return error?.let { Result.failure(it) } ?: runCatching(valor)
    }

    override suspend fun login(email: String, password: String) = responder {
        if (email != admin.email || password != "admin123") throw ApiException(401, "Email o contraseña incorrectos")
        Sesion("token-admin", admin)
    }

    override suspend fun registrar(nombre: String, email: String, password: String) = responder {
        if (usuarios.any { it.email == email }) throw ApiException(409, "El email ya está registrado")
        Sesion("token-nuevo", Usuario(3, nombre, email))
    }

    override suspend fun pedirCodigo(email: String) = responder { }

    override suspend fun restablecer(email: String, codigo: String, passwordNueva: String) = responder {
        if (codigo != "123456") throw ApiException(400, "El código no es válido o ya venció")
    }

    override suspend fun miPerfil() = responder { admin.copy(nombre = "Nombre actualizado") }

    override suspend fun actualizarPerfil(request: PerfilRequest) = responder {
        ultimoPerfil = request
        admin.copy(nombre = request.nombre, email = request.email)
    }

    override suspend fun listar() = responder { usuarios.toList() }

    override suspend fun guardar(id: Long?, request: UsuarioAdminRequest) = responder {
        ultimaPeticionAdmin = request
        Usuario(id ?: 9, request.nombre, request.email, request.tipoUsuarioId)
    }

    override suspend fun eliminar(id: Long) = responder { usuarios.removeAll { it.id == id }; Unit }

    override suspend fun health() = responder { HealthResponse("UP", "CONECTADA", usuarios.size.toLong()) }
}
