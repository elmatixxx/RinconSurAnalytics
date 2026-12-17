package cl.duocuc.rinconsur.usuarios.controller;

import cl.duocuc.rinconsur.usuarios.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.usuarios.model.TipoUsuario;
import cl.duocuc.rinconsur.usuarios.repository.TipoUsuarioRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Catálogo de roles (solo lectura): GET /api/tipo-usuarios y GET /api/tipo-usuarios/{id} */
@RestController
@RequestMapping("/api/tipo-usuarios")
public class TipoUsuarioController {

    private final TipoUsuarioRepository repository;

    public TipoUsuarioController(TipoUsuarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<TipoUsuario> getAll() {
        return repository.findAllByOrderByIdAsc();
    }

    @GetMapping("/{id}")
    public TipoUsuario getById(@PathVariable Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de usuario no encontrado: " + id));
    }
}
