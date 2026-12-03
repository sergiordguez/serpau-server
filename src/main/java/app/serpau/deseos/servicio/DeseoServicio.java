package app.serpau.deseos.servicio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.serpau.compartido.Textos;
import app.serpau.compartido.error.NoEncontradoException;
import app.serpau.deseos.api.DeseoDto;
import app.serpau.deseos.api.DeseoPeticion;
import app.serpau.deseos.dominio.Deseo;
import app.serpau.deseos.dominio.EstadoDeseo;
import app.serpau.deseos.repositorio.DeseoRepositorio;
import app.serpau.lugares.api.VisitaPeticion;
import app.serpau.lugares.dominio.Lugar;
import app.serpau.lugares.servicio.LugarServicio;

@Service
@Transactional(readOnly = true)
public class DeseoServicio {

    private final DeseoRepositorio deseos;
    private final LugarServicio lugares;

    public DeseoServicio(DeseoRepositorio deseos, LugarServicio lugares) {
        this.deseos = deseos;
        this.lugares = lugares;
    }

    /** Sin estado: primero los pendientes y después los cumplidos. */
    public List<DeseoDto> listar(EstadoDeseo estado) {
        List<Deseo> encontrados = new ArrayList<>();
        if (estado == null || estado == EstadoDeseo.PENDIENTE) {
            encontrados.addAll(deseos.pendientes());
        }
        if (estado == null || estado == EstadoDeseo.CUMPLIDO) {
            encontrados.addAll(deseos.cumplidos());
        }
        Map<UUID, Lugar> porId = lugares.porIds(
                encontrados.stream().map(Deseo::getLugarId).filter(Objects::nonNull).distinct().toList());
        return encontrados.stream().map(d -> DeseoDto.de(d, porId.get(d.getLugarId()))).toList();
    }

    @Transactional
    public DeseoDto crear(DeseoPeticion peticion) {
        Lugar lugar = lugarDe(peticion.lugarId());
        Deseo deseo = deseos.save(new Deseo(Textos.limpiar(peticion.titulo()), Textos.limpiar(peticion.notas()),
                peticion.lugarId()));
        return DeseoDto.de(deseo, lugar);
    }

    @Transactional
    public DeseoDto actualizar(UUID id, DeseoPeticion peticion) {
        Deseo deseo = obtenerEntidad(id);
        Lugar lugar = lugarDe(peticion.lugarId());
        deseo.actualizar(Textos.limpiar(peticion.titulo()), Textos.limpiar(peticion.notas()), peticion.lugarId());
        return DeseoDto.de(deseo, lugar);
    }

    @Transactional
    public void eliminar(UUID id) {
        deseos.delete(obtenerEntidad(id));
    }

    /** Si el deseo tiene sitio, cumplirlo cuenta como una visita en esa fecha. */
    @Transactional
    public DeseoDto cumplir(UUID id, LocalDate fecha) {
        Deseo deseo = obtenerEntidad(id);
        Lugar lugar = lugarDe(deseo.getLugarId());
        deseo.cumplir(fecha);
        if (lugar != null) {
            lugares.crearVisita(lugar.getId(), new VisitaPeticion(fecha, null));
        }
        return DeseoDto.de(deseo, lugar);
    }

    /** Vuelve a pendiente. La visita que se creó al cumplirlo se mantiene. */
    @Transactional
    public DeseoDto reabrir(UUID id) {
        Deseo deseo = obtenerEntidad(id);
        deseo.reabrir();
        return DeseoDto.de(deseo, lugarDe(deseo.getLugarId()));
    }

    private Deseo obtenerEntidad(UUID id) {
        return deseos.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el deseo " + id));
    }

    private Lugar lugarDe(UUID lugarId) {
        return lugarId == null ? null : lugares.obtenerEntidad(lugarId);
    }
}
