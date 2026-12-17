package cl.duocuc.rinconsur.usuarios.controller;

import cl.duocuc.rinconsur.usuarios.dto.UsuarioAdminRequest;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.security.Sesion;
import cl.duocuc.rinconsur.usuarios.service.AdminUsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de usuarios. Solo lo puede usar el rol Administrador. */
@RestController
@RequestMapping("/api/admin/usuarios")
public class AdminUsuarioController {

    private final AdminUsuarioService service;

    public AdminUsuarioController(AdminUsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Usuario> listar(@RequestAttribute("sesion") Sesion sesion) {
        return service.listar(sesion);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@RequestAttribute("sesion") Sesion sesion, @Valid @RequestBody UsuarioAdminRequest request) {
        return service.crear(sesion, request);
    }

    @PutMapping("/{id}")
    public Usuario editar(@RequestAttribute("sesion") Sesion sesion, @PathVariable("id") Long id,
                          @Valid @RequestBody UsuarioAdminRequest request) {
        return service.editar(sesion, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@RequestAttribute("sesion") Sesion sesion, @PathVariable("id") Long id) {
        service.eliminar(sesion, id);
    }
}
