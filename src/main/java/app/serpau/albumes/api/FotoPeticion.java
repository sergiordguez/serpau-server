package app.serpau.albumes.api;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FotoPeticion(
        @NotNull UUID fotoId,
        @NotBlank String ruta,
        @NotBlank String rutaMiniatura,
        @NotNull @Positive Integer ancho,
        @NotNull @Positive Integer alto,
        OffsetDateTime tomadaEn,
        @DecimalMin("-90") @DecimalMax("90") Double latitud,
        @DecimalMin("-180") @DecimalMax("180") Double longitud,
        UUID lugarId) {
}
