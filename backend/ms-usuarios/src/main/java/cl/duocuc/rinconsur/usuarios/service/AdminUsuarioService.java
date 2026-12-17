package cl.duocuc.rinconsur.usuarios.service;

import cl.duocuc.rinconsur.usuarios.dto.UsuarioAdminRequest;
import cl.duocuc.rinconsur.usuarios.exception.ConflictException;
import cl.duocuc.rinconsur.usuarios.exception.ForbiddenException;
import cl.duocuc.rinconsur.usuarios.exception.ReglaNegocioException;
import cl.duocuc.rinconsur.usuarios.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.repository.TipoUsuarioRepository;
import cl.duocuc.rinconsur.usuarios.repository.UsuarioRepository;
import cl.duocuc.rinconsur.usuarios.security.Rol;
import cl.duocuc.rinconsur.usuarios.security.Sesion;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestión de cuentas por parte del administrador. Reglas:
 *  - solo el rol Administrador puede usar estas operaciones
 *  - un administrador no puede eliminarse ni quitarse el rol (el sistema quedaría sin administrador)
 */
@Service
public class AdminUsuarioService {

    private final UsuarioRepository repository;
    private final TipoUsuarioRepository tipos;
    private final PasswordEncoder encoder;

    public AdminUsuarioService(UsuarioRepository repository, TipoUsuarioRepository tipos, PasswordEncoder encoder) {
        this.repository = repository;
        this.tipos = tipos;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar(Sesion sesion) {
        exigirAdministrador(sesion);
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional
    public Usuario crear(Sesion sesion, UsuarioAdminRequest request) {
        exigirAdministrador(sesion);
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("El email ya está registrado");
        }
        if (request.password() == null) {
            throw new ReglaNegocioException("La contraseña es obligatoria para una cuenta nueva");
        }
        Usuario usuario = new Usuario();
        usuario.setFechaRegistro(System.currentTimeMillis());
        return guardar(usuario, email, request);
    }

    @Transactional
    public Usuario editar(Sesion sesion, Long id, UsuarioAdminRequest request) {
        exigirAdministrador(sesion);
        Usuario usuario = buscar(id);
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("El email ya está registrado");
        }
        if (id.equals(sesion.usuarioId()) && request.tipoUsuarioId() != Rol.ADMINISTRADOR.getId()) {
            throw new ReglaNegocioException("No puedes quitarte el rol de administrador");
        }
        return guardar(usuario, email, request);
    }

    @Transactional
    public void eliminar(Sesion sesion, Long id) {
        exigirAdministrador(sesion);
        if (id.equals(sesion.usuarioId())) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        repository.delete(buscar(id));
    }

    private Usuario guardar(Usuario usuario, String email, UsuarioAdminRequest request) {
        if (!tipos.existsById(request.tipoUsuarioId())) {
            throw new ReglaNegocioException("El rol seleccionado no existe");
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setTipoUsuarioId(request.tipoUsuarioId());
        if (request.password() != null) {
            usuario.setPassword(encoder.encode(request.password()));
        }
        return repository.save(usuario);
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    private void exigirAdministrador(Sesion sesion) {
        if (sesion.rol() != Rol.ADMINISTRADOR) {
            throw new ForbiddenException("Solo un administrador puede gestionar usuarios");
        }
    }
}
