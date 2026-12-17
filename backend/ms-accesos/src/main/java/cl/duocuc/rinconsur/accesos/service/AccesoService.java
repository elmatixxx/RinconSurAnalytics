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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Lógica de negocio de las muestras de conteo.
 * El controller solo recibe/responde HTTP; las reglas viven aquí (fácil de probar con Mockito).
 */
@Service
public class AccesoService {

    /** Cantidad de accesos físicos de la tienda. */
    public static final int TOTAL_ACCESOS = 4;

    private static final long PLAZO_EDICION_MS = Duration.ofHours(24).toMillis();
    private static final long TOLERANCIA_RELOJ_MS = Duration.ofMinutes(5).toMillis();
    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final String SOLO_CONSULTA = "Tu rol solo permite consultar información";

    private final AccesoRepository repository;

    public AccesoService(AccesoRepository repository) {
        this.repository = repository;
    }

    /** Lista todas las muestras, o solo compradores / tránsito si viene el filtro. */
    @Transactional(readOnly = true)
    public List<Acceso> findAll(Boolean esComprador) {
        if (esComprador == null) {
            return repository.findAllByOrderByTimestampDesc();
        }
        return repository.findByEsCompradorOrderByTimestampDesc(esComprador);
    }

    @Transactional(readOnly = true)
    public Acceso findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de acceso no encontrado: " + id));
    }

    /** El autor sale del token, no del JSON: nadie puede registrar a nombre de otro. */
    @Transactional
    public Acceso create(Sesion sesion, Acceso acceso) {
        if (sesion.rol() == Rol.ANALISTA) {
            throw new ForbiddenException(SOLO_CONSULTA);
        }
        if (acceso.getCodigoCliente() != null) {
            Optional<Acceso> existente = repository.findByCodigoCliente(acceso.getCodigoCliente());
            if (existente.isPresent()) return existente.get();
        }
        long ahora = System.currentTimeMillis();
        if (acceso.getTimestamp() == null) {
            acceso.setTimestamp(ahora);
        } else if (acceso.getTimestamp() > ahora + TOLERANCIA_RELOJ_MS) {
            throw new ReglaNegocioException("La fecha de la muestra no puede ser futura");
        }
        if (acceso.getNumeroAcompanantes() == null) {
            acceso.setNumeroAcompanantes(0);
        }
        acceso.setId(null); // evita que un id enviado por el cliente sobrescriba otro registro
        acceso.setUsuarioId(sesion.usuarioId());
        return repository.save(acceso);
    }

    /** La fecha y el autor originales no cambian. */
    @Transactional
    public Acceso update(Sesion sesion, Long id, Acceso data) {
        Acceso acceso = findById(id);
        validarEdicion(sesion, acceso);
        acceso.setAccesoId(data.getAccesoId());
        acceso.setEsIngreso(data.getEsIngreso());
        acceso.setEsComprador(data.getEsComprador());
        acceso.setRangoEtario(data.getRangoEtario());
        acceso.setGenero(data.getGenero());
        acceso.setNumeroAcompanantes(data.getNumeroAcompanantes() == null ? 0 : data.getNumeroAcompanantes());
        acceso.setObservaciones(data.getObservaciones());
        return repository.save(acceso);
    }

    @Transactional
    public void delete(Sesion sesion, Long id) {
        if (sesion.rol() != Rol.ADMINISTRADOR && sesion.rol() != Rol.SUPERVISOR) {
            throw new ForbiddenException("Solo un supervisor o administrador puede eliminar muestras");
        }
        repository.delete(findById(id));
    }

    /** Operador: solo sus muestras y hasta 24 horas después. Supervisor y administrador: cualquiera. */
    private void validarEdicion(Sesion sesion, Acceso acceso) {
        switch (sesion.rol()) {
            case ADMINISTRADOR, SUPERVISOR -> { }
            case ANALISTA -> throw new ForbiddenException(SOLO_CONSULTA);
            case OPERADOR -> {
                if (!sesion.usuarioId().equals(acceso.getUsuarioId())) {
                    throw new ForbiddenException("Solo puedes editar las muestras que registraste tú");
                }
                if (System.currentTimeMillis() - acceso.getTimestamp() > PLAZO_EDICION_MS) {
                    throw new ForbiddenException("Pasaron más de 24 horas, pide la corrección a un supervisor");
                }
            }
        }
    }

    /** dias = 1 es solo hoy; dias = 7 es hoy más los 6 anteriores. */
    @Transactional(readOnly = true)
    public AnaliticaResponse analitica(int dias, Integer accesoId) {
        if (dias < 1 || dias > 365) {
            throw new ReglaNegocioException("El período debe estar entre 1 y 365 días");
        }
        long desde = LocalDate.now(ZONA).minusDays(dias - 1L).atStartOfDay(ZONA).toInstant().toEpochMilli();
        List<Acceso> muestras = accesoId == null
                ? repository.findByTimestampGreaterThanEqual(desde)
                : repository.findByAccesoIdAndTimestampGreaterThanEqual(accesoId, desde);

        Map<String, Long> horas = muestras.stream().collect(Collectors.groupingBy(
                m -> String.format("%02d:00", Instant.ofEpochMilli(m.getTimestamp()).atZone(ZONA).getHour()),
                TreeMap::new, Collectors.counting()));
        Map<String, Long> rangos = muestras.stream()
                .filter(m -> m.getRangoEtario() != null)
                .collect(Collectors.groupingBy(Acceso::getRangoEtario, TreeMap::new, Collectors.counting()));
        long compradores = muestras.stream().filter(Acceso::getEsComprador).count();

        return new AnaliticaResponse(muestras.size(), muestras.size() - compradores, compradores,
                tramos(horas), tramos(rangos));
    }

    private List<AnaliticaResponse.Tramo> tramos(Map<String, Long> conteo) {
        return conteo.entrySet().stream()
                .map(e -> new AnaliticaResponse.Tramo(e.getKey(), e.getValue()))
                .toList();
    }

    /** Calcula los totales para el Dashboard. */
    @Transactional(readOnly = true)
    public EstadisticasResponse estadisticas() {
        long total = repository.count();
        long compradores = repository.countByEsComprador(true);
        long transito = repository.countByEsComprador(false);
        double porcentaje = total == 0 ? 0.0 : Math.round(transito * 1000.0 / total) / 10.0; // 1 decimal

        List<EstadisticasResponse.AccesoStat> porAcceso = new ArrayList<>();
        for (int i = 1; i <= TOTAL_ACCESOS; i++) {
            porAcceso.add(new EstadisticasResponse.AccesoStat(
                    i,
                    repository.countByAccesoId(i),
                    repository.countByAccesoIdAndEsComprador(i, false),
                    repository.countByAccesoIdAndEsComprador(i, true)
            ));
        }
        return new EstadisticasResponse(total, transito, compradores, porcentaje, porAcceso);
    }
}
