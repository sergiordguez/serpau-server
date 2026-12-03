package app.serpau.lugares.api;

import java.time.OffsetDateTime;

import app.serpau.lugares.dominio.Resena;

public record ResenaDto(
        int personaId,
        String personaNombre,
        int puntuacion,
        Integer precio,
        String texto,
        OffsetDateTime actualizadoEn) {

    public static ResenaDto de(Resena resena) {
        Short precio = resena.getPrecio();
        return new ResenaDto(
                resena.getPersona().getId(),
                resena.getPersona().getNombre(),
                resena.getPuntuacion(),
                precio == null ? null : precio.intValue(),
                resena.getTexto(),
                resena.getActualizadoEn());
    }
}
