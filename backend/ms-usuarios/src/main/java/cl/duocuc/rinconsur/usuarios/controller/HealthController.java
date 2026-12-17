package cl.duocuc.rinconsur.usuarios.controller;

import cl.duocuc.rinconsur.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final UsuarioRepository repository;

    public HealthController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        try {
            return ResponseEntity.ok(Map.of("status", "UP", "baseDatos", "CONECTADA", "totalRegistros", repository.count()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", "UP", "baseDatos", "SIN CONEXION", "totalRegistros", 0));
        }
    }
}
