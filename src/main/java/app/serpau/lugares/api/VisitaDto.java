package app.serpau.lugares.api;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import app.serpau.lugares.dominio.Visita;

public record VisitaDto(UUID id, UUID lugarId, LocalDate fecha, String nota, List<ResenaDto> resenas) {

    public static VisitaDto de(Visita visita, List<ResenaDto> resenas) {
        return new VisitaDto(visita.getId(), visita.getLugarId(), visita.getFecha(), visita.getNota(), resenas);
    }
}
