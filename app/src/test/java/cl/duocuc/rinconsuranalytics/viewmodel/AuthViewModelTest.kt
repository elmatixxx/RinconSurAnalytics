package cl.duocuc.rinconsuranalytics.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas unitarias de AuthViewModel (login y registro) usando el repositorio falso.
 * Estructura de cada test: Arrange (preparar) -> Act (ejecutar) -> Assert (verificar).
 */
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRinconSurRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        repository = FakeRinconSurRepository()
        viewModel = AuthViewModel(repository)
    }

    @Test
    fun `login correcto guarda el usuario y no deja error`() {
        viewModel.login("admin@rinconsur.cl", "admin123")

        val estado = viewModel.uiState.value
        assertNotNull(estado.usuario)
        assertEquals("Administrador", estado.usuario?.nombre)
        assertNull(estado.error)
        assertFalse(estado.isLoading)
    }

    @Test
    fun `login incorrecto muestra el mensaje del backend`() {
        viewModel.login("admin@rinconsur.cl", "clave-mala")

        val estado = viewModel.uiState.value
        assertNull(estado.usuario)
        assertEquals("Email o contraseña incorrectos", estado.error)
    }

    @Test
    fun `login con email invalido no llama al backend`() {
        viewModel.login("no-es-email", "admin123")

        assertEquals("El email no tiene un formato válido", viewModel.uiState.value.error)
        assertEquals(0, repository.llamadasLogin) // la validación local cortó antes de Retrofit
    }

    @Test
    fun `login sin conexion muestra error de red`() {
        repository.simularSinConexion = true

        viewModel.login("admin@rinconsur.cl", "admin123")

        assertEquals("No se pudo conectar con el servidor", viewModel.uiState.value.error)
    }

    @Test
    fun `registro correcto devuelve el usuario creado`() {
        viewModel.registrar("Ana Torres", "ana@rinconsur.cl", "secreto1")

        assertEquals("ana@rinconsur.cl", viewModel.uiState.value.usuario?.email)
    }

    @Test
    fun `registro con email repetido muestra conflicto`() {
        viewModel.registrar("Otro Admin", "admin@rinconsur.cl", "secreto1")

        assertEquals("El email ya está registrado", viewModel.uiState.value.error)
        assertNull(viewModel.uiState.value.usuario)
    }

    @Test
    fun `limpiarError borra el mensaje`() {
        viewModel.login("", "")
        viewModel.limpiarError()

        assertNull(viewModel.uiState.value.error)
    }
}
