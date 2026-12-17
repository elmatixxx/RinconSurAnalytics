package cl.duocuc.rinconsuranalytics.viewmodel

import cl.duocuc.rinconsuranalytics.fakes.FakeAccesosRepository
import cl.duocuc.rinconsuranalytics.fakes.FakeEvidenciaDao
import cl.duocuc.rinconsuranalytics.fakes.FakeUsuariosRepository
import cl.duocuc.rinconsuranalytics.model.Analitica
import cl.duocuc.rinconsuranalytics.model.Tramo
import cl.duocuc.rinconsuranalytics.repository.EvidenciasRepositoryImpl
import cl.duocuc.rinconsuranalytics.util.Campo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.IOException

/** Analítica, gestión de usuarios, estado de servicios y fotos. */
class OtrosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val accesos = FakeAccesosRepository()
    private val usuarios = FakeUsuariosRepository()

    @Test
    fun `la analitica consulta el periodo y acceso pedidos`() {
        accesos.analitica = Analitica(total = 2, porHora = listOf(Tramo("12:00", 2)))
        val viewModel = AnaliticaViewModel(accesos)

        viewModel.cargar(30, accesoId = 3)

        assertEquals(30 to 3, accesos.ultimaConsulta)
        assertEquals(2L, viewModel.uiState.value.datos?.total)
        assertTrue(viewModel.uiState.value.hallazgo.contains("12:00"))
    }

    @Test
    fun `si falla la carga no quedan datos de otro acceso`() {
        val viewModel = AnaliticaViewModel(accesos)
        viewModel.cargar(7, accesoId = 1)
        accesos.conectado = false

        viewModel.cargar(7, accesoId = 2)

        assertNull(viewModel.uiState.value.datos)
        assertFalse(viewModel.uiState.value.cargando)
        assertEquals(true, viewModel.mensaje.value?.esError)
    }

    @Test
    fun `crear usuario valida antes de enviar`() {
        val viewModel = UsuariosViewModel(usuarios)
        viewModel.cargar()
        viewModel.abrirFormulario()

        viewModel.guardar("", "x", "", 2)
        assertEquals(setOf(Campo.NOMBRE, Campo.EMAIL, Campo.PASSWORD), viewModel.uiState.value.errores.keys)
        viewModel.limpiarError(Campo.NOMBRE)
        assertFalse(Campo.NOMBRE in viewModel.uiState.value.errores)

        viewModel.guardar("Eva Ríos", "eva@rinconsur.cl", "secreto1", 4)

        assertEquals(3, viewModel.uiState.value.usuarios.size)
        assertFalse(viewModel.uiState.value.formularioAbierto)
    }

    @Test
    fun `editar usuario sin contrasena no la cambia`() {
        val viewModel = UsuariosViewModel(usuarios)
        viewModel.cargar()
        viewModel.abrirFormulario(viewModel.uiState.value.usuarios.last())

        viewModel.guardar("Operador Nuevo", "operador@rinconsur.cl", "", 3)

        assertNull(usuarios.ultimaPeticionAdmin?.password)
        assertEquals(3, viewModel.uiState.value.usuarios.first { it.id == 2L }.tipoUsuarioId)
    }

    @Test
    fun `eliminar usuario lo quita de la lista y un error la mantiene`() {
        val viewModel = UsuariosViewModel(usuarios)
        viewModel.cargar()
        viewModel.eliminar(viewModel.uiState.value.usuarios.last())
        assertEquals(1, viewModel.uiState.value.usuarios.size)

        usuarios.error = IOException("Sin conexión")
        viewModel.eliminar(viewModel.uiState.value.usuarios.first())
        viewModel.cargar()
        viewModel.abrirFormulario()
        viewModel.guardar("Eva Ríos", "eva@rinconsur.cl", "secreto1", 4)

        assertEquals(1, viewModel.uiState.value.usuarios.size)
        assertTrue("el formulario sigue abierto para reintentar", viewModel.uiState.value.formularioAbierto)
    }

    @Test
    fun `el estado distingue que servicio esta caido`() {
        val viewModel = ConexionViewModel(accesos, usuarios)
        assertFalse(viewModel.uiState.value.accesos.conectado)
        accesos.conectado = false

        viewModel.probar()

        assertTrue(viewModel.uiState.value.usuarios.conectado)
        assertFalse(viewModel.uiState.value.accesos.conectado)
        assertFalse(viewModel.uiState.value.verificando)
    }

    @Test
    fun `las fotos se guardan por acceso y al eliminarlas se borra el archivo`() = runTest {
        val archivo = File.createTempFile("foto", ".jpg")
        val viewModel = EvidenciasViewModel(EvidenciasRepositoryImpl(FakeEvidenciaDao()))

        viewModel.fotoTomada(2, archivo.absolutePath)
        val foto = viewModel.evidencias(2).first().single()
        assertTrue(viewModel.evidencias(1).first().isEmpty())

        viewModel.eliminar(foto)
        assertTrue(viewModel.evidencias(2).first().isEmpty())
        assertFalse(archivo.exists())

        viewModel.fotoFallida()
        assertEquals(true, viewModel.mensaje.value?.esError)
    }
}
