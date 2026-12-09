package cl.torre.movimientos;

import jakarta.validation.constraints.*;

public record MovimientoRequest(
    @NotNull @Positive Long repuestoId,
    @NotBlank @Pattern(regexp="ENTRADA|CONSUMO|DEVOLUCION") String tipo,
    @NotNull @Positive Long cantidad,
    @Positive Long ordenId,
    @Positive Long movimientoOrigenId
) {}
