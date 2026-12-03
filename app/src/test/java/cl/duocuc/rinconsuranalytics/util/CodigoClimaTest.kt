package cl.duocuc.rinconsuranalytics.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de la traducción de códigos WMO de Open-Meteo y la recomendación operativa. */
class CodigoClimaTest {

    @Test
    fun `codigo 0 es despejado`() {
        assertEquals("Despejado", CodigoClima.descripcion(0))
    }

    @Test
    fun `codigos de lluvia se traducen como Lluvia`() {
        assertEquals("Lluvia", CodigoClima.descripcion(61))
        assertEquals("Lluvia", CodigoClima.descripcion(81))
    }

    @Test
    fun `codigo desconocido no rompe la app`() {
        assertEquals("Desconocido", CodigoClima.descripcion(1234))
    }

    @Test
    fun `detecta precipitacion solo en codigos 51 a 99`() {
        assertTrue(CodigoClima.hayPrecipitacion(63))
        assertTrue(CodigoClima.hayPrecipitacion(95))
        assertFalse(CodigoClima.hayPrecipitacion(3))
    }

    @Test
    fun `recomendacion prioriza la lluvia sobre la temperatura`() {
        val texto = CodigoClima.recomendacion(codigo = 61, temperatura = 35.0)
        assertTrue(texto.startsWith("Precipitaciones"))
    }

    @Test
    fun `recomendacion por calor y por frio`() {
        assertTrue(CodigoClima.recomendacion(0, 32.0).startsWith("Calor"))
        assertTrue(CodigoClima.recomendacion(0, 5.0).startsWith("Frío"))
        assertTrue(CodigoClima.recomendacion(1, 20.0).startsWith("Clima estable"))
    }
}
