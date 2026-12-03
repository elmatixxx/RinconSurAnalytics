package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.OpenMeteoApi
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

/**
 * Prueba el cliente Retrofit de la API externa Open-Meteo contra un servidor falso:
 * verifica los parámetros @Query enviados y la conversión de JSON snake_case (@SerializedName).
 */
class ClimaRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: ClimaRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApi::class.java)
        repository = ClimaRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `convierte el JSON de Open-Meteo y envia los parametros correctos`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"latitude":-33.37,"longitude":-70.68,"timezone":"America/Santiago",
                    "current":{"time":"2026-12-03T14:00","temperature_2m":24.3,
                    "relative_humidity_2m":35,"weather_code":1,"wind_speed_10m":9.4}}"""
            )
        )

        val result = repository.getClimaActual(-33.366, -70.678)

        val clima = result.getOrThrow()
        assertEquals(24.3, clima.temperatura, 0.001)
        assertEquals(35, clima.humedad)
        assertEquals(1, clima.codigoClima)

        val path = server.takeRequest().path ?: ""
        assertTrue(path.startsWith("/v1/forecast"))
        assertTrue(path.contains("latitude=-33.366"))
        assertTrue(path.contains("timezone=America"))
    }

    @Test
    fun `respuesta sin bloque current es un error controlado`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"latitude":-33.37}"""))

        val result = repository.getClimaActual(-33.366, -70.678)

        assertTrue(result.isFailure)
    }

    @Test
    fun `error HTTP 500 devuelve falla con el codigo`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.getClimaActual(-33.366, -70.678)

        assertEquals(500, (result.exceptionOrNull() as ApiException).code)
    }
}
