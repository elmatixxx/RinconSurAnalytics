package cl.duocuc.rinconsuranalytics.viewmodel

import cl.duocuc.rinconsuranalytics.model.ClimaActual
import cl.duocuc.rinconsuranalytics.repository.ClimaRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** Pruebas de ClimaViewModel (API externa) con un repositorio falso. */
class ClimaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** Repositorio falso: devuelve el resultado que le indique cada test. */
    private class FakeClimaRepository(private val resultado: Result<ClimaActual>) : ClimaRepository {
        var ultimaLatitud: Double? = null
        override suspend fun getClimaActual(latitud: Double, longitud: Double): Result<ClimaActual> {
            ultimaLatitud = latitud
            return resultado
        }
    }

    @Test
    fun `cargarClima exitoso traduce el codigo y genera recomendacion`() {
        val repo = FakeClimaRepository(Result.success(ClimaActual(temperatura = 18.5, humedad = 40, codigoClima = 0, viento = 7.0)))
        val viewModel = ClimaViewModel(repo)

        viewModel.cargarClima()

        val estado = viewModel.uiState.value
        assertNotNull(estado.clima)
        assertEquals(18.5, estado.clima!!.temperatura, 0.001)
        assertEquals("Despejado", estado.descripcion)
        assertEquals("Clima estable: flujo normal esperado en todos los accesos.", estado.recomendacion)
        assertFalse(estado.isLoading)
        assertNull(estado.error)
    }

    @Test
    fun `cargarClima usa por defecto las coordenadas de Plaza Norte`() {
        val repo = FakeClimaRepository(Result.success(ClimaActual()))
        ClimaViewModel(repo).cargarClima()

        assertEquals(-33.366, repo.ultimaLatitud!!, 0.0001)
    }

    @Test
    fun `cargarClima con error muestra mensaje y deja de cargar`() {
        val repo = FakeClimaRepository(Result.failure(IOException("Sin conexión a la API de clima")))
        val viewModel = ClimaViewModel(repo)

        viewModel.cargarClima()

        val estado = viewModel.uiState.value
        assertEquals("Sin conexión a la API de clima", estado.error)
        assertNull(estado.clima)
        assertFalse(estado.isLoading)
    }
}
