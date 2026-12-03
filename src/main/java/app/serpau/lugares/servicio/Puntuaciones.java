package app.serpau.lugares.servicio;

public final class Puntuaciones {

    private Puntuaciones() {
    }

    /** Redondea la media a un decimal. Sin reseñas, null. */
    public static Double redondear(Double media) {
        if (media == null) {
            return null;
        }
        return Math.round(media * 10) / 10.0;
    }
}
