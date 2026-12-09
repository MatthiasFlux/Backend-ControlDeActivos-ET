package cl.torre.preventivos;

import jakarta.validation.constraints.*;

public record PlanRequest(
    @NotNull @Positive Long activoId,
    @NotNull @Positive Long tecnicoId,
    @NotBlank @Size(max=500) String actividad,
    @NotNull @Positive Long frecuenciaDias,
    @NotNull java.time.LocalDate proximaFecha
) {}
