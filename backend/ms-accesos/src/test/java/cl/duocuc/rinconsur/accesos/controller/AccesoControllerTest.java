package cl.duocuc.rinconsur.accesos.controller;

import cl.duocuc.rinconsur.accesos.dto.EstadisticasResponse;
import cl.duocuc.rinconsur.accesos.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.accesos.exception.UnauthorizedException;
import cl.duocuc.rinconsur.accesos.model.Acceso;
import cl.duocuc.rinconsur.accesos.security.Rol;
import cl.duocuc.rinconsur.accesos.security.Sesion;
import cl.duocuc.rinconsur.accesos.security.TokenService;
import cl.duocuc.rinconsur.accesos.service.AccesoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas del controlador con MockMvc: simula peticiones HTTP (como las de Retrofit)
 * sin levantar el servidor ni conectarse a Supabase. El service es un @MockitoBean.
 */
@WebMvcTest(AccesoController.class)
class AccesoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccesoService service;

    /** Se simula el validador de tokens: todas las peticiones llegan como supervisor. */
    @MockitoBean
    private TokenService tokenService;

    private final Sesion sesion = new Sesion(3L, Rol.SUPERVISOR);

    @BeforeEach
    void iniciarSesion() {
        when(tokenService.validar(any())).thenReturn(sesion);
    }

    private Acceso acceso(long id) {
        Acceso a = new Acceso();
        a.setId(id);
        a.setAccesoId(1);
        a.setEsIngreso(true);
        a.setEsComprador(false);
        a.setNumeroAcompanantes(0);
        a.setTimestamp(1000L);
        return a;
    }

    @Test
    @DisplayName("GET /api/accesos responde 200 con la lista en JSON")
    void getAll_ok() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(acceso(1), acceso(2)));

        mockMvc.perform(get("/api/accesos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].accesoId").value(1))
                .andExpect(jsonPath("$[0].esComprador").value(false))
                .andExpect(jsonPath("$[0].timestamp").value(1000));
    }

    @Test
    @DisplayName("POST /api/accesos válido responde 201 Created")
    void create_ok() throws Exception {
        when(service.create(any(), any(Acceso.class))).thenReturn(acceso(10));

        String json = """
                { "accesoId": 1, "esIngreso": true, "esComprador": false,
                  "rangoEtario": "Adulto (25-60)", "genero": "Hombre", "numeroAcompanantes": 0 }
                """;

        mockMvc.perform(post("/api/accesos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/accesos/10"))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @DisplayName("POST /api/accesos con acceso fuera de rango (5) responde 400")
    void create_invalido() throws Exception {
        String json = """
                { "accesoId": 5, "esIngreso": true, "esComprador": false }
                """;

        mockMvc.perform(post("/api/accesos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.accesoId").exists());

        verify(service, never()).create(any(), any());
    }

    @Test
    @DisplayName("GET /api/accesos/{id} inexistente responde 404 con mensaje")
    void getById_noExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Registro de acceso no encontrado: 99"));

        mockMvc.perform(get("/api/accesos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Registro de acceso no encontrado: 99"));
    }

    @Test
    @DisplayName("DELETE /api/accesos/{id} responde 204")
    void delete_ok() throws Exception {
        mockMvc.perform(delete("/api/accesos/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(sesion, 1L);
    }

    @Test
    @DisplayName("GET /api/accesos/estadisticas devuelve los totales")
    void estadisticas_ok() throws Exception {
        when(service.estadisticas()).thenReturn(new EstadisticasResponse(
                10, 6, 4, 60.0, List.of(new EstadisticasResponse.AccesoStat(1, 10, 6, 4))));

        mockMvc.perform(get("/api/accesos/estadisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(10))
                .andExpect(jsonPath("$.porcentajeTransito").value(60.0))
                .andExpect(jsonPath("$.porAcceso[0].accesoId").value(1));
    }

    @Test
    @DisplayName("Sin token responde 401")
    void sinToken() throws Exception {
        when(tokenService.validar(any())).thenThrow(new UnauthorizedException("Debes iniciar sesión"));

        mockMvc.perform(get("/api/accesos")).andExpect(status().isUnauthorized());
    }
}
