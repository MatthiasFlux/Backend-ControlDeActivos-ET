package cl.torre.tecnicos;

import jakarta.validation.constraints.*;

public record TecnicoRequest(
    @NotBlank @Size(max=500) String nombre,
    @NotBlank @Email @Size(max=500) String email,
    @NotBlank @Size(max=500) String especialidad,
    @NotNull @Positive Long capacidad
) {}
