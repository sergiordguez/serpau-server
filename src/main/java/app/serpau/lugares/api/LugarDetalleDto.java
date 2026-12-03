package app.serpau.lugares.api;

import java.util.List;
import java.util.UUID;

import app.serpau.lugares.dominio.Categoria;

public record LugarDetalleDto(
        UUID id,
        String nombre,
        Categoria categoria,
        String direccion,
        double latitud,
        double longitud,
        List<VisitaDto> visitas) {
}
