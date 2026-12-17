package cl.duocuc.rinconsur.usuarios.service;

import cl.duocuc.rinconsur.usuarios.dto.*;
import cl.duocuc.rinconsur.usuarios.exception.*;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.repository.TipoUsuarioRepository;
import cl.duocuc.rinconsur.usuarios.repository.UsuarioRepository;
import cl.duocuc.rinconsur.usuarios.security.Rol;
import cl.duocuc.rinconsur.usuarios.security.Sesion;
import cl.duocuc.rinconsur.usuarios.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Reglas de cuentas, recuperación y administración, sin base de datos. */
class UsuarioServiceTest {

    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final TipoUsuarioRepository tipos = mock(TipoUsuarioRepository.class);
    private final NotificadorCodigo notificador = mock(NotificadorCodigo.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final TokenService tokens = new TokenService("clave-para-las-pruebas");

    private final UsuarioService service = new UsuarioService(repository, encoder, tokens);
    private final AdminUsuarioService admin = new AdminUsuarioService(repository, tipos, encoder);
    private final RecuperacionService recuperacion = new RecuperacionService(repository, encoder, notificador);

    private Usuario ana;

    @BeforeEach
    void setUp() {
        ana = new Usuario();
        ana.setId(5L);
        ana.setNombre("Ana");
        ana.setEmail("ana@rinconsur.cl");
        ana.setPassword(encoder.encode("secreto1"));
        ana.setTipoUsuarioId(Rol.SUPERVISOR.getId());
        when(repository.findByEmailIgnoreCase("ana@rinconsur.cl")).thenReturn(Optional.of(ana));
        when(repository.findById(5L)).thenReturn(Optional.of(ana));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(tipos.existsById(anyInt())).thenReturn(true);
    }

    @Test
    @DisplayName("login entrega un token con el id y el rol")
    void login_ok() {
        LoginResponse r = service.login("ana@rinconsur.cl", "secreto1");

        assertThat(tokens.validar("Bearer " + r.token())).isEqualTo(new Sesion(5L, Rol.SUPERVISOR));
    }

    @Test
    @DisplayName("login con contraseña incorrecta lanza 401")
    void login_incorrecto() {
        assertThatThrownBy(() -> service.login("ana@rinconsur.cl", "otra")).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    @DisplayName("el registro guarda la contraseña con hash y siempre como operador")
    void registrar_ok() {
        Usuario u = service.registrar(new RegistroRequest("Luis Soto", " LUIS@rinconsur.cl ", "secreto1")).usuario();

        assertThat(u.getEmail()).isEqualTo("luis@rinconsur.cl");
        assertThat(u.getTipoUsuarioId()).isEqualTo(Rol.OPERADOR.getId());
        assertThat(u.getPassword()).isNotEqualTo("secreto1");
        assertThat(encoder.matches("secreto1", u.getPassword())).isTrue();
    }

    @Test
    @DisplayName("el perfil exige la contraseña actual")
    void perfil_passwordActual() {
        assertThatThrownBy(() -> service.actualizarPerfil(5L,
                new PerfilRequest("Ana Díaz", "ana@rinconsur.cl", "mala", null)))
                .isInstanceOf(ReglaNegocioException.class);

        Usuario u = service.actualizarPerfil(5L, new PerfilRequest("Ana Díaz", "ana@rinconsur.cl", "secreto1", "nueva123"));
        assertThat(u.getNombre()).isEqualTo("Ana Díaz");
        assertThat(encoder.matches("nueva123", u.getPassword())).isTrue();
    }

    private String pedirCodigo() {
        recuperacion.solicitarCodigo("ana@rinconsur.cl");
        ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
        verify(notificador).enviar(eq("ana@rinconsur.cl"), codigo.capture());
        return codigo.getValue();
    }

    @Test
    @DisplayName("recuperación: el código correcto cambia la contraseña y sirve una sola vez")
    void recuperar_ok() {
        String codigo = pedirCodigo();

        recuperacion.restablecer("ana@rinconsur.cl", codigo, "nueva123");

        assertThat(encoder.matches("nueva123", ana.getPassword())).isTrue();
        assertThatThrownBy(() -> recuperacion.restablecer("ana@rinconsur.cl", codigo, "otra1234"))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("recuperación: después de 5 intentos fallidos el código ya no sirve")
    void recuperar_maxIntentos() {
        String codigo = pedirCodigo();

        for (int i = 0; i < RecuperacionService.MAX_INTENTOS; i++) {
            assertThatThrownBy(() -> recuperacion.restablecer("ana@rinconsur.cl", "xxxxxx", "nueva123"))
                    .isInstanceOf(ReglaNegocioException.class);
        }
        assertThatThrownBy(() -> recuperacion.restablecer("ana@rinconsur.cl", codigo, "nueva123"))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("recuperación: un correo inexistente no envía nada ni da error")
    void recuperar_correoInexistente() {
        recuperacion.solicitarCodigo("nadie@rinconsur.cl");
        verifyNoInteractions(notificador);
    }

    @Test
    @DisplayName("solo el administrador gestiona usuarios")
    void admin_rol() {
        assertThatThrownBy(() -> admin.listar(new Sesion(5L, Rol.SUPERVISOR))).isInstanceOf(ForbiddenException.class);
    }

    @Test
    @DisplayName("el administrador no puede eliminarse ni quitarse el rol")
    void admin_noSeBloquea() {
        Sesion sesion = new Sesion(5L, Rol.ADMINISTRADOR);

        assertThatThrownBy(() -> admin.eliminar(sesion, 5L)).isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> admin.editar(sesion, 5L, new UsuarioAdminRequest("Ana", "ana@rinconsur.cl", null, 2)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("el administrador crea, edita y elimina cuentas")
    void admin_crud() {
        Sesion sesion = new Sesion(1L, Rol.ADMINISTRADOR);

        Usuario nuevo = admin.crear(sesion, new UsuarioAdminRequest("Eva Ríos", "eva@rinconsur.cl", "secreto1", 4));
        assertThat(nuevo.getTipoUsuarioId()).isEqualTo(4);

        String hashAnterior = ana.getPassword();
        Usuario editado = admin.editar(sesion, 5L, new UsuarioAdminRequest("Ana", "ana@rinconsur.cl", null, 2));
        assertThat(editado.getTipoUsuarioId()).isEqualTo(2);
        assertThat(editado.getPassword()).isEqualTo(hashAnterior);

        admin.eliminar(sesion, 5L);
        verify(repository).delete(ana);
    }
}
