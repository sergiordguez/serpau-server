package app.serpau.albumes.api;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AlbumDetalleDto(
        UUID id,
        String titulo,
        String descripcion,
        LocalDate fecha,
        UUID portadaFotoId,
        List<FotoDto> fotos) {
}
