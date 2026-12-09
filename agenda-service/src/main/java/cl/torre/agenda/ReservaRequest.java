package cl.torre.agenda;

import jakarta.validation.constraints.*;

public record ReservaRequest(
    @NotNull @Positive Long activoId,
    @NotNull @Positive Long tecnicoId,
    @NotNull java.time.LocalDateTime inicio,
    @NotNull java.time.LocalDateTime fin
) {}
