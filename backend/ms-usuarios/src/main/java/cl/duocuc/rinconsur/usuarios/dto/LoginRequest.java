package cl.duocuc.rinconsur.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/usuarios/login -> { "email": "...", "password": "..." } */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio") String email,
        @NotBlank(message = "La contraseña es obligatoria") String password
) {}
