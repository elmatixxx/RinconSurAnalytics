package cl.duocuc.rinconsur.usuarios.controller;

import cl.duocuc.rinconsur.usuarios.dto.*;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.security.Sesion;
import cl.duocuc.rinconsur.usuarios.service.RecuperacionService;
import cl.duocuc.rinconsur.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Cuenta propia: login, registro, recuperación de contraseña y perfil. */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RecuperacionService recuperacionService;

    public UsuarioController(UsuarioService usuarioService, RecuperacionService recuperacionService) {
        this.usuarioService = usuarioService;
        this.recuperacionService = recuperacionService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return usuarioService.login(request.email(), request.password());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return usuarioService.registrar(request);
    }

    /** Responde igual exista o no el correo, para no revelar qué cuentas están registradas. */
    @PostMapping("/recuperar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recuperar(@Valid @RequestBody RecuperarRequest request) {
        recuperacionService.solicitarCodigo(request.email());
    }

    @PostMapping("/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecer(@Valid @RequestBody RestablecerRequest request) {
        recuperacionService.restablecer(request.email(), request.codigo(), request.passwordNueva());
    }

    @GetMapping("/me")
    public Usuario miPerfil(@RequestAttribute("sesion") Sesion sesion) {
        return usuarioService.findById(sesion.usuarioId());
    }

    @PutMapping("/me")
    public Usuario actualizarPerfil(@RequestAttribute("sesion") Sesion sesion, @Valid @RequestBody PerfilRequest request) {
        return usuarioService.actualizarPerfil(sesion.usuarioId(), request);
    }
}
