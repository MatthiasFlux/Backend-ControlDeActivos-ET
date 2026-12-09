package cl.torre.ubicaciones;

import jakarta.validation.constraints.*;

public record UbicacionRequest(
    @NotBlank @Size(max=500) String nombre,
    @NotBlank @Size(max=500) String piso
) {}
