package cl.duocuc.rinconsur.usuarios.dto;

import jakarta.validation.constraints.*;

public record RecuperarRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido") String email
) {}
