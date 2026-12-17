package cl.duocuc.rinconsur.usuarios.dto;

import cl.duocuc.rinconsur.usuarios.model.Usuario;

public record LoginResponse(String token, Usuario usuario) {}
