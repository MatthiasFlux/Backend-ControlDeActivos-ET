package cl.torre.ordenes;

import jakarta.validation.constraints.*;

public record OrdenRequest(
    @Positive Long incidenciaId,
    @NotNull @Positive Long tecnicoId,
    @NotBlank @Size(max=500) String descripcion,
    @NotBlank @Pattern(regexp="ASIGNADA|EN_PROCESO|CERRADA") String estado,
    @Size(max=500) String observacion
) {}
