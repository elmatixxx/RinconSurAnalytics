package cl.duocuc.rinconsuranalytics.viewmodel

import cl.duocuc.rinconsuranalytics.model.Acceso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Pruebas unitarias de RegisterViewModel (formulario, guardar, editar, eliminar, estadísticas). */
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRinconSurRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        repository = FakeRinconSurRepository()
        viewModel = RegisterViewModel(repository) // sin DataStore en las pruebas
    }

    @Test
    fun `acompanantes nunca bajan de cero`() {
        viewModel.onAcompanantesChanged(-1)
        assertEquals(0, viewModel.uiState.value.numeroAcompanantes)

        viewModel.onAcompanantesChanged(1)
        viewModel.onAcompanantesChanged(1)
        assertEquals(2, viewModel.uiState.value.numeroAcompanantes)
    }

    @Test
    fun `guardarRegistro envia los datos del formulario y limpia campos`() {
        // Arrange: el usuario llena el formulario
        viewModel.setUserProfile("Juan", "juan@rinconsur.cl", userId = 7L)
        viewModel.onAccesoChanged(3)
        viewModel.onTipoClienteChanged(true)
        viewModel.onAcompanantesChanged(2)
        viewModel.onObservacionesChanged("Compra en caja 1")

        // Act
        viewModel.guardarRegistro()

        // Assert: lo que llegó al "backend"
        val enviado = repository.ultimoAccesoCreado
        assertNotNull(enviado)
        assertEquals(3, enviado?.accesoId)
        assertEquals(true, enviado?.esComprador)
        assertEquals(2, enviado?.numeroAcompanantes)
        assertEquals(7L, enviado?.usuarioId)

        // Assert: el formulario se limpió y hay mensaje de éxito
        val estado = viewModel.uiState.value
        assertEquals(0, estado.numeroAcompanantes)
        assertEquals("", estado.observaciones)
        assertFalse(estado.isGuardando)
        assertNotNull(estado.mensajeExito)

        // Assert: el registro nuevo aparece en la lista local
        assertEquals(1, viewModel.accesos.value.size)
    }

    @Test
    fun `observaciones vacias se envian como null`() {
        viewModel.onObservacionesChanged("   ")
        viewModel.guardarRegistro()

        assertNull(repository.ultimoAccesoCreado?.observaciones)
    }

    @Test
    fun `guardarRegistro sin conexion muestra error y no limpia el formulario`() {
        repository.simularSinConexion = true
        viewModel.onAcompanantesChanged(1)

        viewModel.guardarRegistro()

        val estado = viewModel.uiState.value
        assertNotNull(estado.error)
        assertEquals(1, estado.numeroAcompanantes)
        assertFalse(estado.isGuardando)
    }

    @Test
    fun `cargarAccesos trae la lista del servidor`() {
        repository.accesosEnServidor.add(Acceso(id = 1, accesoId = 1, esIngreso = true, esComprador = false))
        repository.accesosEnServidor.add(Acceso(id = 2, accesoId = 2, esIngreso = false, esComprador = true))

        viewModel.cargarAccesos()

        assertEquals(2, viewModel.accesos.value.size)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `updateAccess reemplaza el registro editado en la lista`() {
        repository.accesosEnServidor.add(Acceso(id = 1, accesoId = 1, esIngreso = true, esComprador = false))
        viewModel.cargarAccesos()

        val editado = viewModel.accesos.value.first().copy(esComprador = true, numeroAcompanantes = 4)
        viewModel.updateAccess(editado)

        val enLista = viewModel.accesos.value.first()
        assertTrue(enLista.esComprador)
        assertEquals(4, enLista.numeroAcompanantes)
    }

    @Test
    fun `eliminarAcceso lo quita de la lista`() {
        repository.accesosEnServidor.add(Acceso(id = 1, accesoId = 1, esIngreso = true, esComprador = false))
        viewModel.cargarAccesos()

        viewModel.eliminarAcceso(1)

        assertTrue(viewModel.accesos.value.isEmpty())
        assertTrue(repository.accesosEnServidor.isEmpty())
    }

    @Test
    fun `cargarEstadisticas calcula conversion`() {
        repository.accesosEnServidor.add(Acceso(id = 1, accesoId = 1, esIngreso = true, esComprador = true))
        repository.accesosEnServidor.add(Acceso(id = 2, accesoId = 1, esIngreso = true, esComprador = false))
        repository.accesosEnServidor.add(Acceso(id = 3, accesoId = 2, esIngreso = true, esComprador = false))
        repository.accesosEnServidor.add(Acceso(id = 4, accesoId = 2, esIngreso = true, esComprador = false))

        viewModel.cargarEstadisticas()

        val stats = viewModel.estadisticas.value
        assertEquals(4L, stats.total)
        assertEquals(25.0, stats.porcentajeConversion, 0.001)
    }

    @Test
    fun `probarConexion muestra estado UP`() {
        viewModel.probarConexion()

        assertTrue(viewModel.estadoConexion.value.startsWith("Backend UP"))
    }
}
