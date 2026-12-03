package cl.duocuc.rinconsuranalytics.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pruebas unitarias de las reglas de validación de formularios.
 * Son funciones puras: entrada -> salida, sin Android ni red.
 */
class ValidacionesTest {

    @Test
    fun `email valido no devuelve error`() {
        assertNull(Validaciones.validarEmail("operador@rinconsur.cl"))
    }

    @Test
    fun `email vacio devuelve error de obligatorio`() {
        assertEquals("El email es obligatorio", Validaciones.validarEmail("   "))
    }

    @Test
    fun `email sin arroba devuelve error de formato`() {
        assertEquals("El email no tiene un formato válido", Validaciones.validarEmail("operador.rinconsur.cl"))
    }

    @Test
    fun `password corta devuelve error`() {
        assertNotNull(Validaciones.validarPassword("123"))
    }

    @Test
    fun `password de 6 caracteres es valida`() {
        assertNull(Validaciones.validarPassword("123456"))
    }

    @Test
    fun `registro devuelve el primer error encontrado`() {
        // Nombre vacío se valida antes que el email
        assertEquals("El nombre es obligatorio", Validaciones.validarRegistro("", "malo", "1"))
    }

    @Test
    fun `registro completo y correcto no devuelve error`() {
        assertNull(Validaciones.validarRegistro("Juan Pérez", "juan@rinconsur.cl", "secreto1"))
    }

    @Test
    fun `login sin password devuelve error`() {
        assertEquals("La contraseña es obligatoria", Validaciones.validarLogin("juan@rinconsur.cl", ""))
    }
}
