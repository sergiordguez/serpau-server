package app.serpau.albumes.api;

import java.time.LocalDate;
import java.util.UUID;

public record AlbumResumenDto(
        UUID id,
        String titulo,
        String descripcion,
        LocalDate fecha,
        long totalFotos,
        String portadaUrl) {
}
