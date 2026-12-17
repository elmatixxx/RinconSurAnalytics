package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.AccesosApi
import cl.duocuc.rinconsuranalytics.data.remote.UsuariosApi
import cl.duocuc.rinconsuranalytics.fakes.FakePendientesDao
import cl.duocuc.rinconsuranalytics.fakes.pendiente
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.PerfilRequest
import cl.duocuc.rinconsuranalytics.model.ResultadoGuardado
import cl.duocuc.rinconsuranalytics.model.UsuarioAdminRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

/** Prueba Retrofit de verdad contra un servidor HTTP falso (MockWebServer). */
class RepositoriosTest {

    private val server = MockWebServer()
    private val dao = FakePendientesDao()
    private lateinit var accesos: AccesosRepositoryImpl
    private lateinit var usuarios: UsuariosRepositoryImpl

    private val muestra = Acceso(accesoId = 3, esIngreso = true, esComprador = true, numeroAcompanantes = 2)

    @Before
    fun setUp() {
        server.start()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        accesos = AccesosRepositoryImpl(retrofit.create(AccesosApi::class.java), dao)
        usuarios = UsuariosRepositoryImpl(retrofit.create(UsuariosApi::class.java))
    }

    @After
    fun tearDown() = server.shutdown()

    private fun responder(codigo: Int, cuerpo: String = "") =
        server.enqueue(MockResponse().setResponseCode(codigo).setBody(cuerpo))

    private fun cortarConexion() =
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))

    private fun peticion() = server.takeRequest().let { "${it.method} ${it.path}" }

    @Test
    fun `getAccesos convierte el JSON`() = runBlocking {
        responder(200, """[{"id":1,"accesoId":2,"esIngreso":true,"esComprador":false,"timestamp":1000}]""")

        assertEquals(2, accesos.getAccesos().getOrThrow().single().accesoId)
        assertEquals("GET /api/accesos", peticion())
    }

    @Test
    fun `crear envia un codigo unico y devuelve lo guardado`() = runBlocking {
        responder(201, """{"id":10,"accesoId":3,"esIngreso":true,"esComprador":true}""")

        val resultado = accesos.crear(muestra, 7).getOrThrow() as ResultadoGuardado.EnServidor

        assertEquals(10L, resultado.acceso.id)
        assertTrue(server.takeRequest().body.readUtf8().contains("codigoCliente"))
        assertTrue(dao.filas.value.isEmpty())
    }

    @Test
    fun `crear sin conexion guarda la muestra en el telefono`() = runBlocking {
        cortarConexion()

        val resultado = accesos.crear(muestra, 7).getOrThrow()

        assertEquals(ResultadoGuardado.EnDispositivo, resultado)
        val guardada = accesos.pendientes(7).first().single()
        assertEquals(3, guardada.accesoId)
        assertTrue(guardada.timestamp > 0)
    }

    @Test
    fun `crear rechazado por el servidor no queda pendiente`() = runBlocking {
        responder(400, """{"message":"Datos inválidos","errors":{"accesoId":"El acceso debe estar entre 1 y 4"}}""")

        val error = accesos.crear(muestra, 7).exceptionOrNull()

        assertEquals("El acceso debe estar entre 1 y 4", error?.message)
        assertTrue(dao.filas.value.isEmpty())
    }

    @Test
    fun `sincronizar envia lo pendiente y anota lo rechazado`() = runBlocking {
        dao.filas.value = listOf(pendiente("a", 7), pendiente("b", 7), pendiente("c", 9))
        responder(201, """{"id":1,"accesoId":1,"esIngreso":true,"esComprador":false}""")
        responder(403, """{"message":"Sin permiso"}""")

        assertEquals(1, accesos.sincronizar(7).getOrThrow())

        assertEquals(listOf("b", "c"), dao.filas.value.map { it.codigoCliente })
        assertEquals("Sin permiso", dao.filas.value.first().ultimoError)
        accesos.descartarPendiente(dao.filas.value.first())
        assertEquals(1, dao.filas.value.size)
    }

    @Test
    fun `sincronizar se detiene si sigue sin conexion`() = runBlocking {
        dao.filas.value = listOf(pendiente("a", 7), pendiente("b", 7))
        cortarConexion()

        assertTrue(accesos.sincronizar(7).exceptionOrNull() is IOException)
        assertEquals(2, dao.filas.value.size)
    }

    @Test
    fun `actualizar y eliminar usan el id en la ruta`() = runBlocking {
        responder(200, """{"id":5,"accesoId":3,"esIngreso":true,"esComprador":true}""")
        responder(204)

        assertTrue(accesos.actualizar(muestra.copy(id = 5)).isSuccess)
        assertTrue(accesos.eliminar(5).isSuccess)

        assertEquals("PUT /api/accesos/5", peticion())
        assertEquals("DELETE /api/accesos/5", peticion())
        assertTrue(accesos.actualizar(muestra).isFailure)
    }

    @Test
    fun `estadisticas analitica y health`() = runBlocking {
        responder(200, """{"total":4,"compradores":1}""")
        responder(200, """{"total":4,"porHora":[{"etiqueta":"12:00","total":4}]}""")
        responder(200, """{"status":"UP","baseDatos":"CONECTADA","totalRegistros":4}""")

        assertEquals(4L, accesos.getEstadisticas().getOrThrow().total)
        assertEquals("12:00", accesos.getAnalitica(7, 2).getOrThrow().porHora.single().etiqueta)
        assertEquals("UP", accesos.health().getOrThrow().status)
        assertEquals("GET /api/accesos/estadisticas", peticion())
        assertEquals("GET /api/accesos/analitica?dias=7&accesoId=2", peticion())
    }

    @Test
    fun `login y registro devuelven la sesion`() = runBlocking {
        val json = """{"token":"abc","usuario":{"id":1,"nombre":"Ana","email":"ana@rinconsur.cl","tipoUsuarioId":3}}"""
        responder(200, json)
        responder(201, json)

        assertEquals("abc", usuarios.login(" ana@rinconsur.cl ", "secreto1").getOrThrow().token)
        assertEquals(3, usuarios.registrar("Ana", "ana@rinconsur.cl", "secreto1").getOrThrow().usuario.tipoUsuarioId)
        assertTrue(server.takeRequest().body.readUtf8().contains("\"ana@rinconsur.cl\""))
        assertEquals("POST /api/usuarios", peticion())
    }

    @Test
    fun `login 401 entrega el mensaje y el codigo`() = runBlocking {
        responder(401, """{"status":401,"message":"Email o contraseña incorrectos"}""")

        val error = usuarios.login("x@x.cl", "malo").exceptionOrNull() as ApiException

        assertEquals(401, error.code)
        assertEquals("Email o contraseña incorrectos", error.message)
    }

    @Test
    fun `recuperar restablecer y perfil`() = runBlocking {
        responder(204)
        responder(204)
        responder(200, """{"id":1,"nombre":"Ana","email":"ana@rinconsur.cl"}""")
        responder(200, """{"id":1,"nombre":"Ana Díaz","email":"ana@rinconsur.cl"}""")

        assertTrue(usuarios.pedirCodigo("ana@rinconsur.cl").isSuccess)
        assertTrue(usuarios.restablecer("ana@rinconsur.cl", "123456", "nueva123").isSuccess)
        assertEquals("Ana", usuarios.miPerfil().getOrThrow().nombre)
        assertEquals("Ana Díaz",
            usuarios.actualizarPerfil(PerfilRequest("Ana Díaz", "ana@rinconsur.cl", "nueva123")).getOrThrow().nombre)

        assertEquals("POST /api/usuarios/recuperar", peticion())
        assertEquals("POST /api/usuarios/restablecer", peticion())
        assertEquals("GET /api/usuarios/me", peticion())
        assertEquals("PUT /api/usuarios/me", peticion())
    }

    @Test
    fun `CRUD de usuarios del administrador`() = runBlocking {
        val json = """{"id":4,"nombre":"Eva","email":"eva@rinconsur.cl","tipoUsuarioId":4}"""
        val request = UsuarioAdminRequest("Eva", "eva@rinconsur.cl", "secreto1", 4)
        responder(200, "[$json]")
        responder(201, json)
        responder(200, json)
        responder(204)
        responder(200, """{"status":"UP"}""")

        assertEquals(1, usuarios.listar().getOrThrow().size)
        usuarios.guardar(null, request).getOrThrow()
        usuarios.guardar(4, request).getOrThrow()
        assertTrue(usuarios.eliminar(4).isSuccess)
        assertTrue(usuarios.health().isSuccess)

        assertEquals("GET /api/admin/usuarios", peticion())
        assertEquals("POST /api/admin/usuarios", peticion())
        assertEquals("PUT /api/admin/usuarios/4", peticion())
        assertEquals("DELETE /api/admin/usuarios/4", peticion())
    }

    @Test
    fun `un error sin JSON muestra el codigo HTTP`() = runBlocking {
        responder(502, "<html>Bad gateway</html>")

        assertEquals("Error del servidor (HTTP 502)", accesos.getAccesos().exceptionOrNull()?.message)
    }
}
