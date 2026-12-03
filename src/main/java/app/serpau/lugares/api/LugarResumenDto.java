package app.serpau.lugares.api;

import java.time.LocalDate;
import java.util.UUID;

import app.serpau.lugares.dominio.Categoria;

public record LugarResumenDto(
        UUID id,
        String nombre,
        Categoria categoria,
        String direccion,
        double latitud,
        double longitud,
        long visitas,
        LocalDate ultimaVisita,
        Double puntuacionMedia,
        boolean deseoPendiente) {
}
