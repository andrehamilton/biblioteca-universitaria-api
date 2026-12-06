package pe.idat.biblioteca.dto;

public record LibroResponse(Long id, String titulo, String autor, String isbn, int stock) {}
