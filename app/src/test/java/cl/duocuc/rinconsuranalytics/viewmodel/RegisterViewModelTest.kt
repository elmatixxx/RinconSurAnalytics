package cl.duocuc.rinconsuranalytics.viewmodel

import cl.duocuc.rinconsuranalytics.fakes.FakeAccesosRepository
import cl.duocuc.rinconsuranalytics.fakes.pendiente
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.repository.ApiException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAccesosRepository()
    private lateinit var viewModel: RegisterViewModel
    private val operador = Usuario(2, "Operador", "operador@rinconsur.cl", 2)

    @Before
    fun setUp() {
        viewModel = RegisterViewModel(repository)
        viewModel.setUsuario(operador)
    }

    private fun enServidor(vararg compras: Boolean) = compras.forEachIndexed { i, compra ->
        repository.servidor.add(Acceso(id = i + 1L, accesoId = 1, esIngreso = true, esComprador = compra))
    }

    @Test
    fun `los acompanantes van de 0 a 20`() {
        viewModel.onAcompanantesChanged(-1)
        assertEquals(0, viewModel.uiState.value.numeroAcompanantes)

        repeat(25) { viewModel.onAcompanantesChanged(1) }
        assertEquals(20, viewModel.uiState.value.numeroAcompanantes)
    }

    @Test
    fun `guardar envia el formulario y lo limpia`() {
        viewModel.onAccesoChanged(3)
        viewModel.onDireccionChanged(false)
        viewModel.onTipoClienteChanged(true)
        viewModel.onRangoEtarioChanged("Senior (>60)")
        viewModel.onGeneroChanged("Mujer")
        viewModel.onAcompanantesChanged(2)
        viewModel.onObservacionesChanged("Compra en caja 1")

        viewModel.guardarRegistro()

        val guardado = repository.servidor.single()
        assertEquals(3, guardado.accesoId)
        assertFalse(guardado.esIngreso)
        assertTrue(guardado.esComprador)
        assertEquals("Mujer", guardado.genero)
        assertEquals(2, guardado.numeroAcompanantes)
        assertEquals(0, viewModel.uiState.value.numeroAcompanantes)
        assertEquals("", viewModel.uiState.value.observaciones)
        assertEquals(1, viewModel.accesos.value.size)
        assertEquals(false, viewModel.mensaje.value?.esError)
    }

    @Test
    fun `las observaciones en blanco se envian como null`() {
        viewModel.onObservacionesChanged("   ")
        viewModel.guardarRegistro()

        assertNull(repository.servidor.single().observaciones)
    }

    @Test
    fun `observaciones demasiado largas no se guardan`() {
        viewModel.onObservacionesChanged("a".repeat(501))
        viewModel.guardarRegistro()

        assertNotNull(viewModel.uiState.value.errorObservaciones)
        assertTrue(repository.servidor.isEmpty())
    }

    @Test
    fun `sin conexion la muestra queda pendiente y se envia despues`() {
        repository.conectado = false
        viewModel.guardarRegistro()
        assertEquals(1, viewModel.pendientes.value.size)

        repository.conectado = true
        viewModel.cargarAccesos()

        assertTrue(viewModel.pendientes.value.isEmpty())
        assertEquals(1, viewModel.accesos.value.size)
        assertEquals("Se enviaron 1 muestras pendientes", viewModel.mensaje.value?.texto)
    }

    @Test
    fun `si el servidor rechaza la muestra no se pierde lo escrito`() {
        repository.rechazo = ApiException(400, "Datos inválidos")
        viewModel.onObservacionesChanged("algo")

        viewModel.guardarRegistro()

        assertEquals("algo", viewModel.uiState.value.observaciones)
        assertEquals(Mensaje("Datos inválidos", esError = true), viewModel.mensaje.value)
    }

    @Test
    fun `el analista no puede registrar`() {
        viewModel.setUsuario(Usuario(4, "Analista", "analista@rinconsur.cl", 4))
        viewModel.guardarRegistro()

        assertTrue(repository.servidor.isEmpty())
        assertEquals(true, viewModel.mensaje.value?.esError)
    }

    @Test
    fun `sin usuario no se guarda nada`() {
        viewModel.setUsuario(null)
        viewModel.guardarRegistro()

        assertTrue(repository.servidor.isEmpty())
    }

    @Test
    fun `editar y eliminar actualizan la lista`() {
        enServidor(false, false)
        viewModel.cargarAccesos()

        viewModel.updateAccess(viewModel.accesos.value.first().copy(esComprador = true))
        assertTrue(viewModel.accesos.value.first().esComprador)

        viewModel.eliminarAcceso(1)
        assertEquals(listOf(2L), viewModel.accesos.value.map { it.id })
    }

    @Test
    fun `un 403 al editar o eliminar deja la lista igual`() {
        enServidor(false)
        viewModel.cargarAccesos()
        repository.rechazo = ApiException(403, "Sin permiso")

        viewModel.updateAccess(viewModel.accesos.value.first().copy(esComprador = true))
        viewModel.eliminarAcceso(1)

        assertFalse(viewModel.accesos.value.single().esComprador)
        assertEquals("Sin permiso", viewModel.mensaje.value?.texto)
    }

    @Test
    fun `las estadisticas calculan la conversion`() {
        enServidor(true, false, false, false)
        viewModel.cargarEstadisticas()

        assertEquals(25.0, viewModel.estadisticas.value.porcentajeConversion, 0.001)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `sin conexion el historial y las estadisticas avisan`() {
        repository.conectado = false

        viewModel.cargarAccesos()
        assertEquals(true, viewModel.mensaje.value?.esError)
        viewModel.mensajeMostrado()
        viewModel.cargarEstadisticas()
        assertEquals(true, viewModel.mensaje.value?.esError)
    }

    @Test
    fun `cada usuario ve solo sus pendientes y puede descartarlas`() {
        repository.pendientes.value = listOf(pendiente("a", usuarioId = 2), pendiente("b", usuarioId = 5))
        assertEquals(listOf("a"), viewModel.pendientes.value.map { it.codigoCliente })

        viewModel.descartarPendiente(viewModel.pendientes.value.first())
        assertTrue(viewModel.pendientes.value.isEmpty())
    }

    @Test
    fun `al cambiar de usuario se borra lo que habia en memoria`() {
        enServidor(true)
        viewModel.cargarAccesos()

        viewModel.setUsuario(Usuario(5, "Otro", "otro@rinconsur.cl"))

        assertTrue(viewModel.accesos.value.isEmpty())
    }
}
