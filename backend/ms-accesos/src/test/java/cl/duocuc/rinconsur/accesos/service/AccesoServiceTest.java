package cl.duocuc.rinconsur.accesos.service;

import cl.duocuc.rinconsur.accesos.dto.AnaliticaResponse;
import cl.duocuc.rinconsur.accesos.dto.EstadisticasResponse;
import cl.duocuc.rinconsur.accesos.exception.ForbiddenException;
import cl.duocuc.rinconsur.accesos.exception.ReglaNegocioException;
import cl.duocuc.rinconsur.accesos.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.accesos.model.Acceso;
import cl.duocuc.rinconsur.accesos.repository.AccesoRepository;
import cl.duocuc.rinconsur.accesos.security.Rol;
import cl.duocuc.rinconsur.accesos.security.Sesion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de AccesoService.
 * @Mock crea un repositorio FALSO (no toca Supabase) y @InjectMocks lo inyecta en el service.
 * Patrón de cada test: Arrange (preparar) -> Act (ejecutar) -> Assert (verificar).
 */
@ExtendWith(MockitoExtension.class)
class AccesoServiceTest {

    private static final Sesion OPERADOR = new Sesion(7L, Rol.OPERADOR);
    private static final Sesion SUPERVISOR = new Sesion(3L, Rol.SUPERVISOR);
    private static final Sesion ANALISTA = new Sesion(4L, Rol.ANALISTA);

    @Mock
    private AccesoRepository repository;

    @InjectMocks
    private AccesoService service;

    private Acceso nuevoAcceso() {
        Acceso a = new Acceso();
        a.setAccesoId(2);
        a.setEsIngreso(true);
        a.setEsComprador(false);
        a.setRangoEtario("Joven (<25)");
        a.setGenero("Mujer");
        return a;
    }

    @Test
    @DisplayName("create: asigna fecha y acompañantes por defecto y limpia el id")
    void create_asignaValoresPorDefecto() {
        // Arrange
        Acceso entrada = nuevoAcceso();
        entrada.setId(99L);                 // el cliente intenta forzar un id
        entrada.setNumeroAcompanantes(null);
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Acceso guardado = service.create(OPERADOR, entrada);

        // Assert
        assertThat(guardado.getId()).isNull();
        assertThat(guardado.getTimestamp()).isNotNull().isPositive();
        assertThat(guardado.getNumeroAcompanantes()).isZero();
        verify(repository).save(entrada);
    }

    @Test
    @DisplayName("create: respeta la fecha enviada por la app")
    void create_respetaTimestampEnviado() {
        Acceso entrada = nuevoAcceso();
        entrada.setTimestamp(1_700_000_000_000L);
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        Acceso guardado = service.create(OPERADOR, entrada);

        assertThat(guardado.getTimestamp()).isEqualTo(1_700_000_000_000L);
    }

    @Test
    @DisplayName("findAll sin filtro usa el listado completo ordenado")
    void findAll_sinFiltro() {
        when(repository.findAllByOrderByTimestampDesc()).thenReturn(List.of(nuevoAcceso(), nuevoAcceso()));

        List<Acceso> resultado = service.findAll(null);

        assertThat(resultado).hasSize(2);
        verify(repository, never()).findByEsCompradorOrderByTimestampDesc(any());
    }

    @Test
    @DisplayName("findAll con filtro consulta solo compradores")
    void findAll_conFiltroComprador() {
        when(repository.findByEsCompradorOrderByTimestampDesc(true)).thenReturn(List.of());

        service.findAll(true);

        verify(repository).findByEsCompradorOrderByTimestampDesc(true);
        verify(repository, never()).findAllByOrderByTimestampDesc();
    }

    @Test
    @DisplayName("findById lanza 404 si el registro no existe")
    void findById_noExiste_lanzaExcepcion() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("5");
    }

    @Test
    @DisplayName("update modifica los campos del registro existente")
    void update_modificaCampos() {
        Acceso existente = nuevoAcceso();
        existente.setId(1L);
        existente.setTimestamp(123L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        Acceso cambios = nuevoAcceso();
        cambios.setEsComprador(true);
        cambios.setNumeroAcompanantes(3);
        cambios.setObservaciones("Compró en caja 2");

        Acceso actualizado = service.update(SUPERVISOR, 1L, cambios);

        assertThat(actualizado.getEsComprador()).isTrue();
        assertThat(actualizado.getNumeroAcompanantes()).isEqualTo(3);
        assertThat(actualizado.getObservaciones()).isEqualTo("Compró en caja 2");
        assertThat(actualizado.getTimestamp()).isEqualTo(123L); // la fecha original no cambia
    }

    @Test
    @DisplayName("delete elimina un registro existente")
    void delete_existente() {
        Acceso existente = nuevoAcceso();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.delete(SUPERVISOR, 1L);

        verify(repository).delete(existente);
    }

    @Test
    @DisplayName("estadisticas calcula totales y porcentaje de tránsito")
    void estadisticas_calculaTotales() {
        when(repository.count()).thenReturn(10L);
        when(repository.countByEsComprador(true)).thenReturn(4L);
        when(repository.countByEsComprador(false)).thenReturn(6L);
        when(repository.countByAccesoId(anyInt())).thenReturn(0L);
        when(repository.countByAccesoIdAndEsComprador(anyInt(), any())).thenReturn(0L);

        EstadisticasResponse stats = service.estadisticas();

        assertThat(stats.total()).isEqualTo(10);
        assertThat(stats.compradores()).isEqualTo(4);
        assertThat(stats.transito()).isEqualTo(6);
        assertThat(stats.porcentajeTransito()).isEqualTo(60.0);
        assertThat(stats.porAcceso()).hasSize(AccesoService.TOTAL_ACCESOS);
    }

    @Test
    @DisplayName("estadisticas sin datos devuelve 0% (no divide por cero)")
    void estadisticas_sinDatos() {
        when(repository.count()).thenReturn(0L);

        EstadisticasResponse stats = service.estadisticas();

        assertThat(stats.total()).isZero();
        assertThat(stats.porcentajeTransito()).isZero();
    }

    private Acceso muestraDe(long usuarioId, long timestamp) {
        Acceso a = nuevoAcceso();
        a.setId(1L);
        a.setUsuarioId(usuarioId);
        a.setTimestamp(timestamp);
        return a;
    }

    @Test
    @DisplayName("create: el autor sale de la sesión aunque el JSON diga otra cosa")
    void create_autorDesdeSesion() {
        Acceso entrada = nuevoAcceso();
        entrada.setUsuarioId(999L);
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.create(OPERADOR, entrada).getUsuarioId()).isEqualTo(7L);
    }

    @Test
    @DisplayName("create: reenviar el mismo código no duplica la muestra")
    void create_reenvioNoDuplica() {
        Acceso guardado = muestraDe(7L, 1000L);
        Acceso reenvio = nuevoAcceso();
        reenvio.setCodigoCliente("abc");
        when(repository.findByCodigoCliente("abc")).thenReturn(Optional.of(guardado));

        assertThat(service.create(OPERADOR, reenvio)).isSameAs(guardado);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create: rechaza fechas futuras")
    void create_fechaFutura() {
        Acceso entrada = nuevoAcceso();
        entrada.setTimestamp(System.currentTimeMillis() + 3_600_000);

        assertThatThrownBy(() -> service.create(OPERADOR, entrada)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("el analista no puede crear, editar ni eliminar")
    void analista_soloLectura() {
        when(repository.findById(1L)).thenReturn(Optional.of(muestraDe(4L, System.currentTimeMillis())));

        assertThatThrownBy(() -> service.create(ANALISTA, nuevoAcceso())).isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> service.update(ANALISTA, 1L, nuevoAcceso())).isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> service.delete(ANALISTA, 1L)).isInstanceOf(ForbiddenException.class);
    }

    @Test
    @DisplayName("el operador edita lo suyo, pero no lo ajeno ni lo de hace más de 24 horas")
    void operador_reglasDeEdicion() {
        long ahora = System.currentTimeMillis();
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        when(repository.findById(1L)).thenReturn(Optional.of(muestraDe(7L, ahora)));
        assertThat(service.update(OPERADOR, 1L, nuevoAcceso())).isNotNull();

        when(repository.findById(1L)).thenReturn(Optional.of(muestraDe(8L, ahora)));
        assertThatThrownBy(() -> service.update(OPERADOR, 1L, nuevoAcceso()))
                .isInstanceOf(ForbiddenException.class).hasMessageContaining("registraste tú");

        when(repository.findById(1L)).thenReturn(Optional.of(muestraDe(7L, ahora - 25 * 3_600_000L)));
        assertThatThrownBy(() -> service.update(OPERADOR, 1L, nuevoAcceso()))
                .isInstanceOf(ForbiddenException.class).hasMessageContaining("24 horas");
    }

    @Test
    @DisplayName("el operador no puede eliminar")
    void operador_noElimina() {
        assertThatThrownBy(() -> service.delete(OPERADOR, 1L)).isInstanceOf(ForbiddenException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("analitica agrupa por hora y rango etario")
    void analitica_agrupa() {
        Acceso compra = muestraDe(7L, System.currentTimeMillis());
        compra.setEsComprador(true);
        when(repository.findByAccesoIdAndTimestampGreaterThanEqual(eq(2), anyLong()))
                .thenReturn(List.of(compra, muestraDe(7L, compra.getTimestamp())));

        AnaliticaResponse r = service.analitica(7, 2);

        assertThat(r.total()).isEqualTo(2);
        assertThat(r.compradores()).isEqualTo(1);
        assertThat(r.porHora()).hasSize(1);
        assertThat(r.porRangoEtario().get(0).etiqueta()).isEqualTo("Joven (<25)");
        assertThatThrownBy(() -> service.analitica(0, null)).isInstanceOf(ReglaNegocioException.class);
    }
}
