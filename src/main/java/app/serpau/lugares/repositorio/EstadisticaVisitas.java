package app.serpau.lugares.repositorio;

import java.time.LocalDate;
import java.util.UUID;

public record EstadisticaVisitas(UUID lugarId, Long visitas, LocalDate ultimaVisita) {
}
