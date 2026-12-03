package app.serpau.lugares.servicio;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.serpau.compartido.Textos;
import app.serpau.compartido.error.NoEncontradoException;
import app.serpau.compartido.error.PeticionInvalidaException;
import app.serpau.lugares.api.LugarDetalleDto;
import app.serpau.lugares.api.LugarPeticion;
import app.serpau.lugares.api.LugarResumenDto;
import app.serpau.lugares.api.ResenaDto;
import app.serpau.lugares.api.ResenaPeticion;
import app.serpau.lugares.api.VisitaDto;
import app.serpau.lugares.api.VisitaPeticion;
import app.serpau.lugares.dominio.Categoria;
import app.serpau.lugares.dominio.Lugar;
import app.serpau.lugares.dominio.Resena;
import app.serpau.lugares.dominio.Visita;
import app.serpau.lugares.repositorio.EstadisticaVisitas;
import app.serpau.lugares.repositorio.LugarRepositorio;
import app.serpau.lugares.repositorio.MediaPuntuacion;
import app.serpau.lugares.repositorio.ResenaRepositorio;
import app.serpau.lugares.repositorio.VisitaRepositorio;
import app.serpau.personas.dominio.Persona;
import app.serpau.personas.servicio.PersonaServicio;

@Service
@Transactional(readOnly = true)
public class LugarServicio {

    private static final Comparator<LugarResumenDto> ORDEN_LISTADO = Comparator
            .comparing(LugarResumenDto::ultimaVisita, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder()))
            .thenComparing(LugarResumenDto::nombre, String.CASE_INSENSITIVE_ORDER);

    private final LugarRepositorio lugares;
    private final VisitaRepositorio visitas;
    private final ResenaRepositorio resenas;
    private final PersonaServicio personas;

    public LugarServicio(LugarRepositorio lugares, VisitaRepositorio visitas, ResenaRepositorio resenas,
            PersonaServicio personas) {
        this.lugares = lugares;
        this.visitas = visitas;
        this.resenas = resenas;
        this.personas = personas;
    }

    // Lugares

    public List<LugarResumenDto> listar(Categoria categoria) {
        List<Lugar> encontrados = categoria == null ? lugares.findAll() : lugares.findByCategoria(categoria);
        Map<UUID, EstadisticaVisitas> estadisticas = visitas.estadisticas().stream()
                .collect(Collectors.toMap(EstadisticaVisitas::lugarId, Function.identity()));
        Map<UUID, Double> medias = resenas.medias().stream()
                .filter(m -> m.media() != null)
                .collect(Collectors.toMap(MediaPuntuacion::lugarId, MediaPuntuacion::media));
        Set<UUID> conDeseo = new HashSet<>();
        lugares.idsConDeseoPendiente().forEach(id -> conDeseo.add(UUID.fromString(id)));

        return encontrados.stream()
                .map(l -> resumen(l, estadisticas.get(l.getId()), medias.get(l.getId()), conDeseo.contains(l.getId())))
                .sorted(ORDEN_LISTADO)
                .toList();
    }

    public LugarDetalleDto obtener(UUID id) {
        Lugar lugar = obtenerEntidad(id);
        List<Visita> deLugar = visitas.findByLugarIdOrderByFechaDescCreadoEnDesc(id);
        Map<UUID, List<ResenaDto>> porVisita = resenasPorVisita(deLugar.stream().map(Visita::getId).toList());

        List<VisitaDto> visitasDto = deLugar.stream()
                .map(v -> VisitaDto.de(v, porVisita.getOrDefault(v.getId(), List.of())))
                .toList();
        return new LugarDetalleDto(lugar.getId(), lugar.getNombre(), lugar.getCategoria(), lugar.getDireccion(),
                lugar.getLatitud(), lugar.getLongitud(), visitasDto);
    }

    @Transactional
    public LugarResumenDto crear(LugarPeticion peticion) {
        Lugar lugar = lugares.save(new Lugar(Textos.limpiar(peticion.nombre()), peticion.categoria(),
                Textos.limpiar(peticion.direccion()), peticion.latitud(), peticion.longitud()));
        return resumen(lugar, null, null, false);
    }

    @Transactional
    public LugarResumenDto actualizar(UUID id, LugarPeticion peticion) {
        Lugar lugar = obtenerEntidad(id);
        lugar.actualizar(Textos.limpiar(peticion.nombre()), peticion.categoria(),
                Textos.limpiar(peticion.direccion()), peticion.latitud(), peticion.longitud());
        EstadisticaVisitas estadistica = visitas.estadisticas(id).stream().findFirst().orElse(null);
        Double media = resenas.medias(id).stream().findFirst().map(MediaPuntuacion::media).orElse(null);
        return resumen(lugar, estadistica, media, lugares.tieneDeseoPendiente(id));
    }

    /** Las visitas y reseñas se borran en cascada en la BD; fotos y deseos quedan sin sitio. */
    @Transactional
    public void eliminar(UUID id) {
        lugares.delete(obtenerEntidad(id));
    }

    public Lugar obtenerEntidad(UUID id) {
        return lugares.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el sitio " + id));
    }

    public Map<UUID, Lugar> porIds(Collection<UUID> ids) {
        return lugares.findAllById(ids).stream().collect(Collectors.toMap(Lugar::getId, Function.identity()));
    }

    // Visitas

    @Transactional
    public VisitaDto crearVisita(UUID lugarId, VisitaPeticion peticion) {
        obtenerEntidad(lugarId);
        Visita visita = visitas.save(new Visita(lugarId, peticion.fecha(), Textos.limpiar(peticion.nota())));
        return VisitaDto.de(visita, List.of());
    }

    @Transactional
    public VisitaDto editarVisita(UUID id, VisitaPeticion peticion) {
        Visita visita = obtenerVisita(id);
        visita.actualizar(peticion.fecha(), Textos.limpiar(peticion.nota()));
        return VisitaDto.de(visita, resenasPorVisita(List.of(id)).getOrDefault(id, List.of()));
    }

    @Transactional
    public void eliminarVisita(UUID id) {
        visitas.delete(obtenerVisita(id));
    }

    // Reseñas

    @Transactional
    public ResenaDto guardarResena(UUID visitaId, short personaId, ResenaPeticion peticion) {
        Visita visita = obtenerVisita(visitaId);
        if (obtenerEntidad(visita.getLugarId()).getCategoria() == Categoria.CIUDAD) {
            throw new PeticionInvalidaException("Las ciudades no llevan reseñas");
        }
        Resena resena = resenas.deVisitaYPersona(visitaId, personaId).orElseGet(() -> {
            Persona persona = personas.obtener(personaId);
            return new Resena(visitaId, persona);
        });
        Short precio = peticion.precio() == null ? null : peticion.precio().shortValue();
        resena.actualizar(peticion.puntuacion().shortValue(), precio, Textos.limpiar(peticion.texto()));
        return ResenaDto.de(resenas.save(resena));
    }

    @Transactional
    public void eliminarResena(UUID visitaId, short personaId) {
        Resena resena = resenas.deVisitaYPersona(visitaId, personaId)
                .orElseThrow(() -> new NoEncontradoException("No hay reseña de esa persona en la visita " + visitaId));
        resenas.delete(resena);
    }

    // Auxiliares

    private Visita obtenerVisita(UUID id) {
        return visitas.findById(id).orElseThrow(() -> new NoEncontradoException("No existe la visita " + id));
    }

    private Map<UUID, List<ResenaDto>> resenasPorVisita(List<UUID> visitaIds) {
        if (visitaIds.isEmpty()) {
            return Map.of();
        }
        return resenas.deVisitas(visitaIds).stream()
                .collect(Collectors.groupingBy(Resena::getVisitaId,
                        Collectors.mapping(ResenaDto::de, Collectors.toList())));
    }

    private static LugarResumenDto resumen(Lugar lugar, EstadisticaVisitas estadistica, Double media,
            boolean deseoPendiente) {
        return new LugarResumenDto(
                lugar.getId(),
                lugar.getNombre(),
                lugar.getCategoria(),
                lugar.getDireccion(),
                lugar.getLatitud(),
                lugar.getLongitud(),
                estadistica == null ? 0 : estadistica.visitas(),
                estadistica == null ? null : estadistica.ultimaVisita(),
                Puntuaciones.redondear(media),
                deseoPendiente);
    }
}
