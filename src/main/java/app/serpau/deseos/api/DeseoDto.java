package app.serpau.deseos.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import app.serpau.deseos.dominio.Deseo;
import app.serpau.lugares.dominio.Categoria;
import app.serpau.lugares.dominio.Lugar;

public record DeseoDto(
        UUID id,
        String titulo,
        String notas,
        LugarBreve lugar,
        LocalDate cumplidoEn,
        OffsetDateTime creadoEn) {

    public record LugarBreve(UUID id, String nombre, Categoria categoria, double latitud, double longitud) {
    }

    public static DeseoDto de(Deseo deseo, Lugar lugar) {
        LugarBreve breve = lugar == null ? null
                : new LugarBreve(lugar.getId(), lugar.getNombre(), lugar.getCategoria(), lugar.getLatitud(),
                        lugar.getLongitud());
        return new DeseoDto(deseo.getId(), deseo.getTitulo(), deseo.getNotas(), breve, deseo.getCumplidoEn(),
                deseo.getCreadoEn());
    }
}
