package cl.duocuc.rinconsur.usuarios.controller;

import cl.duocuc.rinconsur.usuarios.dto.LoginResponse;
import cl.duocuc.rinconsur.usuarios.exception.UnauthorizedException;
import cl.duocuc.rinconsur.usuarios.model.Usuario;
import cl.duocuc.rinconsur.usuarios.security.TokenService;
import cl.duocuc.rinconsur.usuarios.service.RecuperacionService;
import cl.duocuc.rinconsur.usuarios.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService service;
    @MockitoBean
    private RecuperacionService recuperacionService;
    @MockitoBean
    private TokenService tokenService;

    @Test
    @DisplayName("POST /login responde token y usuario, sin la contraseña")
    void login_ok() throws Exception {
        Usuario u = new Usuario();
        u.setEmail("admin@rinconsur.cl");
        u.setPassword("hash");
        when(service.login("admin@rinconsur.cl", "admin123")).thenReturn(new LoginResponse("tok", u));

        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@rinconsur.cl\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("tok"))
                .andExpect(jsonPath("$.usuario.email").value("admin@rinconsur.cl"))
                .andExpect(jsonPath("$.usuario.password").doesNotExist())
                .andExpect(jsonPath("$.usuario.codigoRecuperacion").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/usuarios con email inválido responde 400 con el campo")
    void registro_emailInvalido() throws Exception {
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"no-es-email\",\"password\":\"123456\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("GET /me sin token responde 401")
    void me_sinToken() throws Exception {
        when(tokenService.validar(any())).thenThrow(new UnauthorizedException("Debes iniciar sesión"));

        mockMvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
    }
}
