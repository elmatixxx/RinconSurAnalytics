package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.ApiService
import cl.duocuc.rinconsuranalytics.model.Acceso
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

/**
 * Prueba la capa Retrofit REAL contra un servidor HTTP FALSO (MockWebServer).
 * Verifica que:
 *  - Retrofit arma bien las peticiones (método, ruta, JSON enviado)
 *  - Gson convierte bien el JSON de respuesta a objetos Kotlin
 *  - El repositorio traduce los errores HTTP a Result.failure con el mensaje del backend
 */
class RinconSurRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: RinconSurRepositoryImpl
    private var servidorApagado = false

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()

        // Mismo armado que RetrofitClient, pero apuntando al servidor falso
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        repository = RinconSurRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        if (!servidorApagado) server.shutdown()
    }

    @Test
    fun `getAccesos hace GET y convierte el JSON en lista`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """[{"id":1,"accesoId":2,"esIngreso":true,"esComprador":false,"numeroAcompanantes":1,"timestamp":1000},
                    {"id":2,"accesoId":4,"esIngreso":false,"esComprador":true,"numeroAcompanantes":0,"timestamp":2000}]"""
            )
        )

        val result = repository.getAccesos()

        assertTrue(result.isSuccess)
        val lista = result.getOrThrow()
        assertEquals(2, lista.size)
        assertEquals(2, lista[0].accesoId)
        assertEquals(true, lista[1].esComprador)

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/accesos", request.path)
    }

    @Test
    fun `crearAcceso hace POST con el objeto en JSON`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(201).setBody(
                """{"id":10,"accesoId":3,"esIngreso":true,"esComprador":true,"numeroAcompanantes":2,"timestamp":5000}"""
            )
        )

        val result = repository.crearAcceso(
            Acceso(accesoId = 3, esIngreso = true, esComprador = true, numeroAcompanantes = 2)
        )

        assertEquals(10L, result.getOrThrow().id)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/accesos", request.path)
        val body = request.body.readUtf8()
        assertTrue(body.contains("\"accesoId\":3"))
        assertTrue(body.contains("\"esComprador\":true"))
    }

    @Test
    fun `eliminarAcceso con 204 se considera exito`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))

        val result = repository.eliminarAcceso(5)

        assertTrue(result.isSuccess)
        val request = server.takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("/api/accesos/5", request.path)
    }

    @Test
    fun `login 401 devuelve el mensaje del backend`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(401)
                .setBody("""{"status":401,"message":"Email o contraseña incorrectos"}""")
        )

        val result = repository.login("x@x.cl", "malo")

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as ApiException
        assertEquals(401, error.code)
        assertEquals("Email o contraseña incorrectos", error.message)
    }

    @Test
    fun `error 400 con detalle por campo muestra el detalle`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(400).setBody(
                """{"status":400,"message":"Datos inválidos","errors":{"accesoId":"El acceso debe estar entre 1 y 4"}}"""
            )
        )

        val result = repository.crearAcceso(Acceso(accesoId = 9, esIngreso = true, esComprador = false))

        assertEquals("El acceso debe estar entre 1 y 4", result.exceptionOrNull()?.message)
    }

    @Test
    fun `servidor apagado devuelve error de conexion`() = runBlocking {
        server.shutdown() // simula backend caído
        servidorApagado = true

        val result = repository.getEstadisticas()

        assertTrue(result.exceptionOrNull() is IOException)
    }
}
