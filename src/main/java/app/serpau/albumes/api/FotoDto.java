package app.serpau.albumes.api;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import app.serpau.albumes.dominio.Foto;

public record FotoDto(
        UUID id,
        String url,
        String miniaturaUrl,
        int ancho,
        int alto,
        OffsetDateTime tomadaEn,
        Double latitud,
        Double longitud,
        UUID lugarId) {

    /** urls: ruta en Storage → URL firmada. */
    public static FotoDto de(Foto foto, Map<String, String> urls) {
        return new FotoDto(
                foto.getId(),
                urls.get(foto.getRuta()),
                urls.get(foto.getRutaMiniatura()),
                foto.getAncho(),
                foto.getAlto(),
                foto.getTomadaEn(),
                foto.getLatitud(),
                foto.getLongitud(),
                foto.getLugarId());
    }
}
