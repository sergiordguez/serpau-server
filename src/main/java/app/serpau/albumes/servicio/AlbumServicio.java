package app.serpau.albumes.servicio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.serpau.albumes.api.AlbumDetalleDto;
import app.serpau.albumes.api.AlbumPeticion;
import app.serpau.albumes.api.AlbumResumenDto;
import app.serpau.albumes.api.FotoDto;
import app.serpau.albumes.api.FotoPeticion;
import app.serpau.albumes.api.SubidaDto;
import app.serpau.albumes.dominio.Album;
import app.serpau.albumes.dominio.Foto;
import app.serpau.albumes.repositorio.AlbumRepositorio;
import app.serpau.albumes.repositorio.ConteoFotos;
import app.serpau.albumes.repositorio.FotoRepositorio;
import app.serpau.compartido.DespuesDeConfirmar;
import app.serpau.compartido.Textos;
import app.serpau.compartido.almacenamiento.AlmacenamientoFotos;
import app.serpau.compartido.error.NoEncontradoException;
import app.serpau.compartido.error.PeticionInvalidaException;
import app.serpau.lugares.servicio.LugarServicio;

@Service
@Transactional(readOnly = true)
public class AlbumServicio {

    private final AlbumRepositorio albumes;
    private final FotoRepositorio fotos;
    private final AlmacenamientoFotos almacenamiento;
    private final LugarServicio lugares;

    public AlbumServicio(AlbumRepositorio albumes, FotoRepositorio fotos, AlmacenamientoFotos almacenamiento,
            LugarServicio lugares) {
        this.albumes = albumes;
        this.fotos = fotos;
        this.almacenamiento = almacenamiento;
        this.lugares = lugares;
    }

    // Álbumes

    public List<AlbumResumenDto> listar() {
        List<Album> todos = albumes.todosOrdenados();
        Map<UUID, Long> totales = fotos.conteos().stream()
                .collect(Collectors.toMap(ConteoFotos::albumId, ConteoFotos::total));

        // Portada elegida, o la primera foto del álbum si no hay
        Map<UUID, String> portadas = new HashMap<>();
        for (Object[] fila : fotos.primerasMiniaturas()) {
            portadas.put(UUID.fromString((String) fila[0]), (String) fila[1]);
        }
        List<UUID> elegidas = todos.stream().map(Album::getPortadaFotoId).filter(id -> id != null).toList();
        fotos.findAllById(elegidas).forEach(f -> portadas.put(f.getAlbumId(), f.getRutaMiniatura()));

        Map<String, String> urls = almacenamiento.firmarLectura(portadas.values());
        return todos.stream()
                .map(a -> resumen(a, totales.getOrDefault(a.getId(), 0L), urls.get(portadas.get(a.getId()))))
                .toList();
    }

    public AlbumDetalleDto obtener(UUID id) {
        Album album = obtenerEntidad(id);
        List<Foto> deAlbum = fotos.deAlbum(id);
        Map<String, String> urls = almacenamiento.firmarLectura(rutasDe(deAlbum));
        return new AlbumDetalleDto(album.getId(), album.getTitulo(), album.getDescripcion(), album.getFecha(),
                album.getPortadaFotoId(), deAlbum.stream().map(f -> FotoDto.de(f, urls)).toList());
    }

    @Transactional
    public AlbumResumenDto crear(AlbumPeticion peticion) {
        Album album = albumes.save(new Album(Textos.limpiar(peticion.titulo()),
                Textos.limpiar(peticion.descripcion()), peticion.fecha()));
        return resumen(album, 0, null);
    }

    @Transactional
    public AlbumResumenDto actualizar(UUID id, AlbumPeticion peticion) {
        Album album = obtenerEntidad(id);
        album.actualizar(Textos.limpiar(peticion.titulo()), Textos.limpiar(peticion.descripcion()), peticion.fecha());
        return resumenDe(album);
    }

    /** Las fotos se borran en cascada en la BD; sus ficheros, al confirmar la transacción. */
    @Transactional
    public void eliminar(UUID id) {
        Album album = obtenerEntidad(id);
        List<String> rutas = rutasDe(fotos.deAlbum(id));
        albumes.delete(album);
        DespuesDeConfirmar.ejecutar(() -> almacenamiento.borrar(rutas));
    }

    @Transactional
    public void cambiarPortada(UUID albumId, UUID fotoId) {
        Album album = obtenerEntidad(albumId);
        Foto foto = obtenerFoto(fotoId);
        if (!foto.getAlbumId().equals(albumId)) {
            throw new PeticionInvalidaException("La foto " + fotoId + " no es de este álbum");
        }
        album.cambiarPortada(fotoId);
    }

    // Fotos

    /** Reserva un id de foto y devuelve las URLs firmadas para subir la foto y su miniatura. */
    public SubidaDto prepararSubida(UUID albumId) {
        obtenerEntidad(albumId);
        UUID fotoId = UUID.randomUUID();
        RutasFoto rutas = RutasFoto.de(albumId, fotoId);
        return new SubidaDto(fotoId, rutas.ruta(), rutas.rutaMiniatura(),
                almacenamiento.firmarSubida(rutas.ruta()), almacenamiento.firmarSubida(rutas.rutaMiniatura()));
    }

    @Transactional
    public FotoDto registrarFoto(UUID albumId, FotoPeticion peticion) {
        obtenerEntidad(albumId);
        if (!RutasFoto.de(albumId, peticion.fotoId()).coinciden(peticion.ruta(), peticion.rutaMiniatura())) {
            throw new PeticionInvalidaException("Las rutas no corresponden a esta foto y este álbum");
        }
        if (fotos.existsById(peticion.fotoId())) {
            throw new PeticionInvalidaException("La foto " + peticion.fotoId() + " ya está registrada");
        }
        if (peticion.lugarId() != null) {
            lugares.obtenerEntidad(peticion.lugarId());
        }

        Foto foto = fotos.save(new Foto(peticion.fotoId(), albumId, peticion.ruta(), peticion.rutaMiniatura(),
                peticion.ancho(), peticion.alto(), peticion.tomadaEn(), peticion.latitud(), peticion.longitud(),
                peticion.lugarId()));
        return FotoDto.de(foto, almacenamiento.firmarLectura(List.of(foto.getRuta(), foto.getRutaMiniatura())));
    }

    /** Si era la portada, la BD la deja a null. */
    @Transactional
    public void eliminarFoto(UUID fotoId) {
        Foto foto = obtenerFoto(fotoId);
        List<String> rutas = List.of(foto.getRuta(), foto.getRutaMiniatura());
        fotos.delete(foto);
        DespuesDeConfirmar.ejecutar(() -> almacenamiento.borrar(rutas));
    }

    // Auxiliares

    private Album obtenerEntidad(UUID id) {
        return albumes.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el álbum " + id));
    }

    private Foto obtenerFoto(UUID id) {
        return fotos.findById(id).orElseThrow(() -> new NoEncontradoException("No existe la foto " + id));
    }

    private AlbumResumenDto resumenDe(Album album) {
        String rutaPortada = null;
        if (album.getPortadaFotoId() != null) {
            rutaPortada = fotos.findById(album.getPortadaFotoId()).map(Foto::getRutaMiniatura).orElse(null);
        }
        if (rutaPortada == null) {
            rutaPortada = fotos.deAlbum(album.getId()).stream().findFirst().map(Foto::getRutaMiniatura).orElse(null);
        }
        String url = rutaPortada == null ? null : almacenamiento.firmarLectura(List.of(rutaPortada)).get(rutaPortada);
        return resumen(album, fotos.countByAlbumId(album.getId()), url);
    }

    private static List<String> rutasDe(List<Foto> lista) {
        List<String> rutas = new ArrayList<>(lista.size() * 2);
        for (Foto foto : lista) {
            rutas.add(foto.getRuta());
            rutas.add(foto.getRutaMiniatura());
        }
        return rutas;
    }

    private static AlbumResumenDto resumen(Album album, long totalFotos, String portadaUrl) {
        return new AlbumResumenDto(album.getId(), album.getTitulo(), album.getDescripcion(), album.getFecha(),
                totalFotos, portadaUrl);
    }
}
