package pe.idat.biblioteca.dto;

import java.time.LocalDateTime;

public record PrestamoResponse(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        Long libroId,
        String libroTitulo,
        LocalDateTime fechaPrestamo,
        LocalDateTime fechaDevolucionEsperada,
        LocalDateTime fechaDevolucionReal,
        String estado
) {}
