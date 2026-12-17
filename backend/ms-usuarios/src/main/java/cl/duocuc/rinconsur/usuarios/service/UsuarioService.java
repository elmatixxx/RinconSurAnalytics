package cl.duocuc.rinconsur.usuarios.service;

import cl.duocuc.rinconsur.usuarios.dto.LoginResponse;
import cl.duocuc.rinconsur.usuarios.dto.PerfilRequest;
import cl.duocuc.rinconsur.usuarios.dto.RegistroRequest;
import cl.duocuc.rinconsur.usuarios.exception.ConflictException;
import cl.duocuc.rinconsur.usuarios.exception.ReglaNegocioException;
import cl.duocuc.rinconsur.usuarios.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.usuarios.exception.UnauthorizedException;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.repository.UsuarioRepository;
import cl.duocuc.rinconsur.usuarios.security.Rol;
import cl.duocuc.rinconsur.usuarios.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Operaciones que cada usuario hace sobre su propia cuenta. */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder, TokenService tokenService) {
        this.repository = repository;
        this.encoder = encoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public Usuario findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(String email, String password) {
        Usuario usuario = repository.findByEmailIgnoreCase(email.trim())
                .filter(u -> encoder.matches(password, u.getPassword()))
                .orElseThrow(() -> new UnauthorizedException("Email o contraseña incorrectos"));
        return conToken(usuario);
    }

    @Transactional
    public LoginResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("El email ya está registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(encoder.encode(request.password()));
        usuario.setTipoUsuarioId(Rol.OPERADOR.getId());
        usuario.setFechaRegistro(System.currentTimeMillis());
        return conToken(repository.save(usuario));
    }

    /** Pide la contraseña actual aunque solo cambie el nombre: evita cambios en un equipo desbloqueado. */
    @Transactional
    public Usuario actualizarPerfil(Long id, PerfilRequest request) {
        Usuario usuario = findById(id);
        if (!encoder.matches(request.passwordActual(), usuario.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("El email ya está registrado");
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        if (request.passwordNueva() != null) {
            usuario.setPassword(encoder.encode(request.passwordNueva()));
        }
        return repository.save(usuario);
    }

    private LoginResponse conToken(Usuario usuario) {
        String token = tokenService.emitir(usuario.getId(), Rol.desdeId(usuario.getTipoUsuarioId()));
        return new LoginResponse(token, usuario);
    }
}
