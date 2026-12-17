package cl.duocuc.rinconsur.usuarios.config;

import cl.duocuc.rinconsur.usuarios.model.TipoUsuario;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.repository.TipoUsuarioRepository;
import cl.duocuc.rinconsur.usuarios.repository.UsuarioRepository;
import cl.duocuc.rinconsur.usuarios.security.Rol;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Crea los 4 roles y una cuenta de prueba por rol. Se ejecuta en cada arranque sin duplicar datos. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final TipoUsuarioRepository tipos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public DatosIniciales(TipoUsuarioRepository tipos, UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.tipos = tipos;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (Rol rol : Rol.values()) {
            if (!tipos.existsById(rol.getId())) {
                tipos.save(new TipoUsuario(rol.getId(), rol.getNombre()));
            }
        }
        tipos.flush();

        cifrarPasswordsAntiguas();

        crearSiFalta("Administrador Rincón Sur", "admin@rinconsur.cl", "admin123", Rol.ADMINISTRADOR);
        crearSiFalta("Operador Plaza Norte", "operador@rinconsur.cl", "operador123", Rol.OPERADOR);
        crearSiFalta("Supervisor de Turno", "supervisor@rinconsur.cl", "supervisor123", Rol.SUPERVISOR);
        crearSiFalta("Analista Comercial", "analista@rinconsur.cl", "analista123", Rol.ANALISTA);
    }

    /** Las cuentas creadas en la versión anterior tenían la contraseña en texto plano. */
    private void cifrarPasswordsAntiguas() {
        for (Usuario u : usuarios.findAll()) {
            if (!u.getPassword().startsWith("$2")) {
                u.setPassword(encoder.encode(u.getPassword()));
                usuarios.save(u);
            }
        }
    }

    private void crearSiFalta(String nombre, String email, String password, Rol rol) {
        if (usuarios.existsByEmailIgnoreCase(email)) return;
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setTipoUsuarioId(rol.getId());
        u.setFechaRegistro(System.currentTimeMillis());
        usuarios.save(u);
    }
}
