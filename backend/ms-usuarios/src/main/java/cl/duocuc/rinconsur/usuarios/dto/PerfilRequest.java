package cl.duocuc.rinconsur.usuarios.dto;

import jakarta.validation.constraints.*;

/** passwordNueva es opcional: si viene null se mantiene la contraseña actual. */
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres") String nombre,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido") String email,
        @NotBlank(message = "Ingresa tu contraseña actual") String passwordActual,
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres") String passwordNueva
) {}
