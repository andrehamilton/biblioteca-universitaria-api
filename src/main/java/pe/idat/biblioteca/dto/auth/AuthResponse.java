package pe.idat.biblioteca.dto.auth;

import java.util.Set;

public record AuthResponse(String token, String tipo, Long usuarioId, String nombre, String email, Set<String> roles) {}
