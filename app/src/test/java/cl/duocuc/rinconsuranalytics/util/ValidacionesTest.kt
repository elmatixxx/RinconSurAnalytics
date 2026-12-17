package cl.duocuc.rinconsuranalytics.util

import cl.duocuc.rinconsuranalytics.model.Analitica
import cl.duocuc.rinconsuranalytics.model.Tramo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun `email vacio mal escrito y correcto`() {
        assertEquals("El email es obligatorio", Validaciones.validarEmail(" "))
        assertEquals("El email no tiene un formato válido", Validaciones.validarEmail("ana@correo"))
        assertNull(Validaciones.validarEmail(" ana@rinconsur.cl "))
    }

    @Test
    fun `largo de la contrasena`() {
        assertNotNull(Validaciones.validarPassword(""))
        assertNotNull(Validaciones.validarPassword("12345"))
        assertNull(Validaciones.validarPassword("123456"))
        assertNotNull(Validaciones.validarPassword("a".repeat(73)))
    }

    @Test
    fun `largo del nombre`() {
        assertNotNull(Validaciones.validarNombre(""))
        assertNotNull(Validaciones.validarNombre("Al"))
        assertNotNull(Validaciones.validarNombre("a".repeat(101)))
        assertNull(Validaciones.validarNombre("Ana"))
    }

    @Test
    fun `el registro marca cada campo con error`() {
        val errores = Validaciones.registro("", "x", "123", "456")

        assertEquals(setOf(Campo.NOMBRE, Campo.EMAIL, Campo.PASSWORD, Campo.CONFIRMACION), errores.keys)
        assertTrue(Validaciones.registro("Ana", "ana@rinconsur.cl", "secreto1", "secreto1").isEmpty())
    }

    @Test
    fun `el codigo de recuperacion son 6 numeros`() {
        assertTrue(Campo.CODIGO in Validaciones.restablecer("12a456", "secreto1", "secreto1"))
        assertTrue(Validaciones.restablecer("123456", "secreto1", "secreto1").isEmpty())
    }

    @Test
    fun `en el perfil la contrasena nueva es opcional pero la actual no`() {
        assertTrue(Validaciones.perfil("Ana", "ana@rinconsur.cl", "actual", "", "").isEmpty())
        assertEquals(setOf(Campo.PASSWORD_ACTUAL), Validaciones.perfil("Ana", "ana@rinconsur.cl", "", "", "").keys)
        assertTrue(Campo.PASSWORD in Validaciones.perfil("Ana", "ana@rinconsur.cl", "actual", "123", "123"))
    }

    @Test
    fun `un usuario nuevo necesita contrasena y uno editado no`() {
        assertTrue(Campo.PASSWORD in Validaciones.usuarioAdmin("Ana", "ana@rinconsur.cl", "", esNuevo = true))
        assertTrue(Validaciones.usuarioAdmin("Ana", "ana@rinconsur.cl", "", esNuevo = false).isEmpty())
    }

    @Test
    fun `limite de observaciones`() {
        assertNull(Validaciones.validarObservaciones("a".repeat(500)))
        assertNotNull(Validaciones.validarObservaciones("a".repeat(501)))
    }

    @Test
    fun `el hallazgo usa la hora punta y el publico principal`() {
        val datos = Analitica(
            total = 10,
            porHora = listOf(Tramo("12:00", 3), Tramo("13:00", 7)),
            porRangoEtario = listOf(Tramo("Joven (<25)", 6), Tramo("Senior (>60)", 4))
        )

        val texto = Textos.hallazgo(datos)

        assertTrue(texto.contains("13:00, con 70%"))
        assertTrue(texto.contains("Joven"))
        assertEquals("Todavía no hay muestras en este período.", Textos.hallazgo(Analitica()))
    }

    @Test
    fun `nombres de los accesos`() {
        assertEquals("Acceso 1: Conexión Mall", Textos.nombreAcceso(1))
        assertEquals("Acceso 2: Tienda Vecina", Textos.nombreAcceso(2))
        assertEquals("Acceso 4", Textos.nombreAcceso(4))
    }
}
