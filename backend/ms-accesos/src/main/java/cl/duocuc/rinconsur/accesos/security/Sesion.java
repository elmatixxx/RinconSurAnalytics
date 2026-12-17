package cl.duocuc.rinconsur.accesos.security;

/** Datos del usuario que vienen dentro del token. */
public record Sesion(Long usuarioId, Rol rol) {}
