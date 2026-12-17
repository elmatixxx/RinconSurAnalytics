package cl.duocuc.rinconsuranalytics.viewmodel

import cl.duocuc.rinconsuranalytics.fakes.FakeSesionStore
import cl.duocuc.rinconsuranalytics.fakes.FakeUsuariosRepository
import cl.duocuc.rinconsuranalytics.model.Sesion
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.repository.ApiException
import cl.duocuc.rinconsuranalytics.util.Campo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeUsuariosRepository()
    private val store = FakeSesionStore()
    private val viewModel by lazy { AuthViewModel(repository, store) }
    private val estado get() = viewModel.uiState.value

    @Test
    fun `login correcto abre y guarda la sesion`() {
        viewModel.login("admin@rinconsur.cl", "admin123")

        assertEquals("Administrador", estado.usuario?.nombre)
        assertEquals("token-admin", store.token)
        assertFalse(estado.isLoading)
    }

    @Test
    fun `login incorrecto muestra el mensaje del backend`() {
        viewModel.login("admin@rinconsur.cl", "otra-clave")

        assertNull(estado.usuario)
        assertEquals(Mensaje("Email o contraseña incorrectos", esError = true), viewModel.mensaje.value)

        viewModel.mensajeMostrado()
        assertNull(viewModel.mensaje.value)
    }

    @Test
    fun `un formulario invalido no llama al backend`() {
        viewModel.login("no-es-email", "")

        assertEquals(setOf(Campo.EMAIL, Campo.PASSWORD), estado.errores.keys)
        assertEquals(0, repository.llamadas)

        viewModel.limpiarError(Campo.EMAIL)
        assertEquals(setOf(Campo.PASSWORD), estado.errores.keys)
    }

    @Test
    fun `registro correcto entra directo y el email repetido avisa`() {
        viewModel.registrar("Otro", "admin@rinconsur.cl", "secreto1", "secreto1")
        assertNull(estado.usuario)
        assertEquals("El email ya está registrado", viewModel.mensaje.value?.texto)

        viewModel.registrar("Ana Torres", "ana@rinconsur.cl", "secreto1", "secreto1")
        assertEquals("ana@rinconsur.cl", estado.usuario?.email)
    }

    @Test
    fun `registro con contrasenas distintas no se envia`() {
        viewModel.registrar("Ana Torres", "ana@rinconsur.cl", "secreto1", "secreto2")

        assertTrue(Campo.CONFIRMACION in estado.errores)
        assertEquals(0, repository.llamadas)
    }

    private fun conSesionGuardada() {
        store.guardada = Sesion("token-viejo", Usuario(1, "Guardado", "admin@rinconsur.cl", 1))
    }

    @Test
    fun `la huella reanuda la sesion guardada y refresca el perfil`() {
        conSesionGuardada()
        assertTrue(estado.haySesionGuardada)
        assertNull("sin huella no se debe usar el token", store.token)

        viewModel.reanudarSesion()

        assertEquals("Nombre actualizado", estado.usuario?.nombre)
        assertEquals("token-viejo", store.token)
    }

    @Test
    fun `la huella sin conexion entra con los datos guardados`() {
        conSesionGuardada()
        repository.error = IOException("Sin conexión")

        viewModel.reanudarSesion()

        assertEquals("Guardado", estado.usuario?.nombre)
    }

    @Test
    fun `la huella con sesion vencida pide la contrasena`() {
        conSesionGuardada()
        repository.error = ApiException(401, "Tu sesión expiró")

        viewModel.reanudarSesion()

        assertNull(estado.usuario)
        assertFalse(estado.haySesionGuardada)
        assertNull(store.guardada)
    }

    @Test
    fun `si el servidor falla la sesion guardada se conserva`() {
        conSesionGuardada()
        repository.error = ApiException(500, "Error")

        viewModel.reanudarSesion()

        assertNull(estado.usuario)
        assertNotNull(store.guardada)
    }

    @Test
    fun `sin sesion guardada la huella no entra`() {
        viewModel.reanudarSesion()

        assertNull(estado.usuario)
        assertEquals(true, viewModel.mensaje.value?.esError)
    }

    @Test
    fun `recuperacion completa de contrasena`() {
        viewModel.pedirCodigo("malo")
        assertTrue(Campo.EMAIL in estado.errores)

        viewModel.pedirCodigo("admin@rinconsur.cl")
        assertEquals(PasoRecuperacion.CAMBIAR_PASSWORD, estado.pasoRecuperacion)

        viewModel.restablecer("admin@rinconsur.cl", "12", "nueva123", "nueva123")
        assertTrue(Campo.CODIGO in estado.errores)

        viewModel.restablecer("admin@rinconsur.cl", "000000", "nueva123", "nueva123")
        assertEquals(PasoRecuperacion.CAMBIAR_PASSWORD, estado.pasoRecuperacion)

        viewModel.restablecer("admin@rinconsur.cl", "123456", "nueva123", "nueva123")
        assertEquals(PasoRecuperacion.LISTO, estado.pasoRecuperacion)
    }

    @Test
    fun `actualizar el perfil cambia la sesion guardada`() {
        viewModel.login("admin@rinconsur.cl", "admin123")

        viewModel.actualizarPerfil("Nuevo Nombre", "admin@rinconsur.cl", "", "", "")
        assertTrue(Campo.PASSWORD_ACTUAL in estado.errores)

        viewModel.actualizarPerfil("Nuevo Nombre", "admin@rinconsur.cl", "admin123", "", "")

        assertNull("en blanco no cambia la contraseña", repository.ultimoPerfil?.passwordNueva)
        assertTrue(estado.perfilGuardado)
        assertEquals("Nuevo Nombre", store.guardada?.usuario?.nombre)

        viewModel.reiniciarFormulario()
        assertFalse(estado.perfilGuardado)
    }

    @Test
    fun `cerrar sesion borra todo`() {
        viewModel.login("admin@rinconsur.cl", "admin123")
        viewModel.cerrarSesion()

        assertNull(estado.usuario)
        assertNull(store.token)
        assertNull(store.guardada)
    }
}
