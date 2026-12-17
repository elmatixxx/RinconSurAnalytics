package cl.duocuc.rinconsur.accesos.controller;

import cl.duocuc.rinconsur.accesos.repository.AccesoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/health -> lo usa la pantalla "Configuración API" de la app para comprobar
 * que el backend responde Y que la base de datos de Supabase está conectada.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final AccesoRepository accesoRepository;

    public HealthController(AccesoRepository accesoRepository) {
        this.accesoRepository = accesoRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        try {
            body.put("baseDatos", "CONECTADA");
            body.put("totalRegistros", accesoRepository.count());
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            body.put("baseDatos", "SIN CONEXION");
            body.put("totalRegistros", 0);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }
    }
}
