package pe.idat.biblioteca.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record PrestamoRequest(
        @NotNull Long usuarioId,
        @NotNull Long libroId,
        @NotNull @Future LocalDateTime fechaDevolucionEsperada
) {}
