package app.serpau.albumes.api;

import java.util.UUID;

public record SubidaDto(
        UUID fotoId,
        String ruta,
        String rutaMiniatura,
        String urlSubida,
        String urlSubidaMiniatura) {
}
