package app.serpau.lugares.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResenaPeticion(
        @NotNull @Min(1) @Max(5) Integer puntuacion,
        @Min(1) @Max(4) Integer precio,
        @Size(max = 4000) String texto) {
}
