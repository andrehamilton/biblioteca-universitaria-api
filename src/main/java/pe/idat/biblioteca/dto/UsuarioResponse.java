package pe.idat.biblioteca.dto;

import java.util.Set;

public record UsuarioResponse(Long id, String nombre, String email, boolean activo, Set<String> roles) {}
