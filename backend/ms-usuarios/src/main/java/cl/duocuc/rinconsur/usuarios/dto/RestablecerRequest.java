package cl.duocuc.rinconsur.usuarios.dto;

import jakarta.validation.constraints.*;

public record RestablecerRequest(
        @NotBlank(message = "El email es obligatorio") String email,
        @NotBlank(message = "El código es obligatorio") String codigo,
        @NotNull(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres") String passwordNueva
) {}
