package pe.idat.biblioteca.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LibroRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 100) String autor,
        @NotBlank @Size(max = 20) String isbn,
        @Min(0) int stock
) {}
