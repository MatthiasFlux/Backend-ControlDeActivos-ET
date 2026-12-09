package cl.torre.repuestos;

import jakarta.validation.constraints.*;

public record RepuestoRequest(
    @NotBlank @Size(max=500) String nombre,
    @NotBlank @Size(max=500) String unidad,
    @NotNull @PositiveOrZero Long minimo
) {}
