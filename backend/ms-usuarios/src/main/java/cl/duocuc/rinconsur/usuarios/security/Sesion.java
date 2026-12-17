package cl.duocuc.rinconsur.usuarios.security;

/** Datos del usuario que vienen dentro del token. */
public record Sesion(Long usuarioId, Rol rol) {}
