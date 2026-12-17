package cl.duocuc.rinconsur.usuarios.dto;

import jakarta.validation.constraints.*;

/** Alta y edición hecha por un administrador. Al editar, password null = no cambiar. */
public record UsuarioAdminRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres") String nombre,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido") String email,
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres") String password,
        @NotNull(message = "El rol es obligatorio") Integer tipoUsuarioId
) {}
