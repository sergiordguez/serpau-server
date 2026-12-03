package app.serpau.albumes.servicio;

import java.util.UUID;

/** Rutas de una foto en Storage: albumes/{albumId}/{fotoId}.jpg y su miniatura. */
public record RutasFoto(String ruta, String rutaMiniatura) {

    public static RutasFoto de(UUID albumId, UUID fotoId) {
        String base = "albumes/" + albumId + "/" + fotoId;
        return new RutasFoto(base + ".jpg", base + "_min.jpg");
    }

    public boolean coinciden(String ruta, String rutaMiniatura) {
        return this.ruta.equals(ruta) && this.rutaMiniatura.equals(rutaMiniatura);
    }
}
