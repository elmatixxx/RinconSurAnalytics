package cl.duocuc.rinconsur.accesos.controller;

import cl.duocuc.rinconsur.accesos.dto.AnaliticaResponse;
import cl.duocuc.rinconsur.accesos.dto.EstadisticasResponse;
import cl.duocuc.rinconsur.accesos.model.Acceso;
import cl.duocuc.rinconsur.accesos.security.Sesion;
import cl.duocuc.rinconsur.accesos.service.AccesoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de las muestras de conteo. La app Android los llama con Retrofit:
 *   GET    /api/accesos                 -> listar (opcional ?esComprador=true|false)
 *   GET    /api/accesos/{id}            -> ver uno
 *   POST   /api/accesos                 -> crear
 *   PUT    /api/accesos/{id}            -> actualizar
 *   DELETE /api/accesos/{id}            -> eliminar
 *   GET    /api/accesos/estadisticas    -> totales para el Dashboard
 */
@RestController
@RequestMapping("/api/accesos")
public class AccesoController {

    private final AccesoService service;

    public AccesoController(AccesoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Acceso> getAll(@RequestParam(required = false) Boolean esComprador) {
        return service.findAll(esComprador);
    }

    // Va antes de /{id} solo por orden de lectura; Spring prioriza la ruta literal igualmente.
    @GetMapping("/estadisticas")
    public EstadisticasResponse estadisticas() {
        return service.estadisticas();
    }

    @GetMapping("/analitica")
    public AnaliticaResponse analitica(@RequestParam(defaultValue = "1") int dias,
                                       @RequestParam(required = false) Integer accesoId) {
        return service.analitica(dias, accesoId);
    }

    @GetMapping("/{id}")
    public Acceso getById(@PathVariable Long id) {
        return service.findById(id);
    }

    /** Responde 201 Created con el registro guardado (ya con id). */
    @PostMapping
    public ResponseEntity<Acceso> create(@RequestAttribute("sesion") Sesion sesion, @Valid @RequestBody Acceso acceso) {
        Acceso created = service.create(sesion, acceso);
        return ResponseEntity.created(URI.create("/api/accesos/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Acceso update(@RequestAttribute("sesion") Sesion sesion, @PathVariable Long id, @Valid @RequestBody Acceso acceso) {
        return service.update(sesion, id, acceso);
    }

    /** Responde 204 No Content (sin cuerpo). */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestAttribute("sesion") Sesion sesion, @PathVariable Long id) {
        service.delete(sesion, id);
    }
}
