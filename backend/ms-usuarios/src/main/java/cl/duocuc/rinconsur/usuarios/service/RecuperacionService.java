package cl.duocuc.rinconsur.usuarios.service;

import cl.duocuc.rinconsur.usuarios.exception.ReglaNegocioException;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;

/**
 * Recuperación de contraseña con un código de 6 dígitos.
 * El código se guarda con hash, dura 15 minutos, sirve una vez y admite 5 intentos.
 */
@Service
public class RecuperacionService {

    static final int MAX_INTENTOS = 5;
    private static final long VIGENCIA_MS = Duration.ofMinutes(15).toMillis();
    private static final String CODIGO_INVALIDO = "El código no es válido o ya venció";

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final NotificadorCodigo notificador;
    private final SecureRandom random = new SecureRandom();

    public RecuperacionService(UsuarioRepository repository, PasswordEncoder encoder, NotificadorCodigo notificador) {
        this.repository = repository;
        this.encoder = encoder;
        this.notificador = notificador;
    }

    @Transactional
    public void solicitarCodigo(String email) {
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(usuario -> {
            String codigo = String.format("%06d", random.nextInt(1_000_000));
            usuario.setCodigoRecuperacion(encoder.encode(codigo));
            usuario.setCodigoExpira(System.currentTimeMillis() + VIGENCIA_MS);
            usuario.setCodigoIntentos(0);
            repository.save(usuario);
            notificador.enviar(usuario.getEmail(), codigo);
        });
    }

    // noRollbackFor: el intento fallido se tiene que guardar aunque se responda con error
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void restablecer(String email, String codigo, String passwordNueva) {
        Usuario usuario = repository.findByEmailIgnoreCase(email.trim())
                .filter(this::codigoVigente)
                .orElseThrow(() -> new ReglaNegocioException(CODIGO_INVALIDO));

        if (!encoder.matches(codigo.trim(), usuario.getCodigoRecuperacion())) {
            usuario.setCodigoIntentos(usuario.getCodigoIntentos() + 1);
            repository.save(usuario);
            throw new ReglaNegocioException(CODIGO_INVALIDO);
        }

        usuario.setPassword(encoder.encode(passwordNueva));
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoExpira(null);
        usuario.setCodigoIntentos(null);
        repository.save(usuario);
    }

    private boolean codigoVigente(Usuario u) {
        return u.getCodigoRecuperacion() != null
                && u.getCodigoExpira() > System.currentTimeMillis()
                && u.getCodigoIntentos() < MAX_INTENTOS;
    }
}
