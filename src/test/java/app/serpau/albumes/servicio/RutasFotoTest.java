package app.serpau.albumes.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class RutasFotoTest {

    private final UUID album = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID foto = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void construyeLasRutasDelAlbum() {
        RutasFoto rutas = RutasFoto.de(album, foto);

        assertEquals("albumes/" + album + "/" + foto + ".jpg", rutas.ruta());
        assertEquals("albumes/" + album + "/" + foto + "_min.jpg", rutas.rutaMiniatura());
    }

    @Test
    void aceptaSoloLasRutasEsperadas() {
        RutasFoto rutas = RutasFoto.de(album, foto);

        assertTrue(rutas.coinciden(rutas.ruta(), rutas.rutaMiniatura()));
        assertFalse(rutas.coinciden("albumes/otro/" + foto + ".jpg", rutas.rutaMiniatura()));
        assertFalse(rutas.coinciden(rutas.rutaMiniatura(), rutas.ruta()));
    }
}
