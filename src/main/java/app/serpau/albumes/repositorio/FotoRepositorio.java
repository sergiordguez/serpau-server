package app.serpau.albumes.repositorio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.serpau.albumes.dominio.Foto;

public interface FotoRepositorio extends JpaRepository<Foto, UUID> {

    /** Orden del álbum: por fecha de la foto, y las que no tienen fecha al final. */
    @Query("""
            select f from Foto f
            where f.albumId = :albumId
            order by f.tomadaEn asc nulls last, f.creadoEn asc
            """)
    List<Foto> deAlbum(@Param("albumId") UUID albumId);

    @Query("""
            select new app.serpau.albumes.repositorio.ConteoFotos(f.albumId, count(f))
            from Foto f
            group by f.albumId
            """)
    List<ConteoFotos> conteos();

    long countByAlbumId(UUID albumId);

    /** Miniatura de la primera foto de cada álbum, en el mismo orden que deAlbum. Filas: [album_id, ruta_miniatura]. */
    @Query(value = """
            select distinct on (album_id) cast(album_id as text), ruta_miniatura
            from serpau.foto
            order by album_id, tomada_en asc nulls last, creado_en asc
            """, nativeQuery = true)
    List<Object[]> primerasMiniaturas();
}
