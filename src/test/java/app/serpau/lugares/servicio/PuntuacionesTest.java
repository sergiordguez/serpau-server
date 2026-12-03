package app.serpau.lugares.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PuntuacionesTest {

    @Test
    void redondeaAUnDecimal() {
        assertEquals(4.3, Puntuaciones.redondear(4.333));
        assertEquals(4.7, Puntuaciones.redondear(4.666));
        assertEquals(4.5, Puntuaciones.redondear(4.5));
    }

    @Test
    void sinResenasDevuelveNull() {
        assertNull(Puntuaciones.redondear(null));
    }
}
