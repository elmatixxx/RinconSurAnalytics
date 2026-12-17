package cl.duocuc.rinconsur.usuarios.security;

import cl.duocuc.rinconsur.usuarios.exception.UnauthorizedException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenServiceTest {

    private final TokenService tokens = new TokenService("clave-para-las-pruebas");

    @Test
    void rechazaTokenAusenteOAlterado() {
        String token = tokens.emitir(1L, Rol.OPERADOR);

        assertThatThrownBy(() -> tokens.validar(null)).isInstanceOf(UnauthorizedException.class);
        assertThatThrownBy(() -> tokens.validar("Bearer x" + token)).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void rechazaTokenFirmadoConOtraClave() {
        String ajeno = new TokenService("otra-clave-distinta-larga").emitir(1L, Rol.ADMINISTRADOR);

        assertThatThrownBy(() -> tokens.validar("Bearer " + ajeno)).isInstanceOf(UnauthorizedException.class);
    }
}
