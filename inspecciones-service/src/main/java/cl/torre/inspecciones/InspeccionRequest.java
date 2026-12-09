package cl.torre.inspecciones;

import jakarta.validation.constraints.*;

public record InspeccionRequest(
    @NotNull @Positive Long activoId,
    @NotNull java.time.LocalDate fecha,
    @NotBlank @Size(max=500) String hallazgo,
    @NotBlank @Pattern(regexp="CONFORME|REQUIERE_ATENCION") String resultado
) {}
