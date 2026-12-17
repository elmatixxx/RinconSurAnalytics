package cl.duocuc.rinconsuranalytics.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    private val hora = 60 * 60 * 1000L
    private val ahora = 100 * hora
    private fun muestra(autor: Long, hace: Long) =
        Acceso(id = 1, accesoId = 1, esIngreso = true, esComprador = false, usuarioId = autor, timestamp = ahora - hace)

    @Test
    fun `cada id del backend corresponde a su rol`() {
        assertEquals(listOf(Administrador, Operador, Supervisor, Analista), (1..4).map { Rol.desdeId(it) })
    }

    @Test
    fun `un rol desconocido recibe los permisos minimos`() {
        assertEquals(Analista, Rol.desdeId(99))
    }

    @Test
    fun `el operador edita solo lo suyo y por 24 horas`() {
        assertTrue(Operador.puedeEditar(muestra(autor = 7, hace = 23 * hora), 7, ahora))
        assertFalse(Operador.puedeEditar(muestra(autor = 7, hace = 25 * hora), 7, ahora))
        assertFalse(Operador.puedeEditar(muestra(autor = 8, hace = hora), 7, ahora))
        assertFalse(Operador.puedeEditar(muestra(autor = 7, hace = hora), null, ahora))
    }

    @Test
    fun `supervisor y administrador editan cualquier muestra`() {
        val ajena = muestra(autor = 8, hace = 90 * hora)
        listOf<Rol>(Supervisor, Administrador).forEach { rol ->
            assertTrue(rol.puedeEditar(ajena, 7, ahora))
            assertTrue(rol.puedeEliminar)
        }
    }

    @Test
    fun `el analista solo consulta`() {
        assertFalse(Analista.puedeRegistrar)
        assertFalse(Analista.puedeEliminar)
        assertFalse(Analista.puedeEditar(muestra(autor = 7, hace = 0), 7, ahora))
    }

    @Test
    fun `solo el administrador gestiona usuarios`() {
        assertEquals(listOf<Rol>(Administrador), Rol.todos.filter { it.puedeGestionarUsuarios })
    }

    @Test
    fun `porcentajes sin datos no dividen por cero`() {
        assertEquals(0, Analitica().porcentajeCompra)
        assertEquals(0.0, Estadisticas().porcentajeConversion, 0.0)
        assertEquals(0f, AccesoStat(1, 0, 0, 0).proporcionTransito)
        assertEquals(0.75f, AccesoStat(1, 4, 3, 1).proporcionTransito)
        assertEquals(25, Analitica(total = 4, compradores = 1).porcentajeCompra)
    }
}
