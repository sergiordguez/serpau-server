package app.serpau.lugares.repositorio;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.serpau.lugares.dominio.Resena;

public interface ResenaRepositorio extends JpaRepository<Resena, UUID> {

    @Query("""
            select r from Resena r join fetch r.persona p
            where r.visitaId in :visitaIds
            order by p.id
            """)
    List<Resena> deVisitas(@Param("visitaIds") Collection<UUID> visitaIds);

    @Query("""
            select r from Resena r join fetch r.persona p
            where r.visitaId = :visitaId and p.id = :personaId
            """)
    Optional<Resena> deVisitaYPersona(@Param("visitaId") UUID visitaId, @Param("personaId") Short personaId);

    @Query("""
            select new app.serpau.lugares.repositorio.MediaPuntuacion(v.lugarId, avg(r.puntuacion))
            from Resena r, Visita v
            where r.visitaId = v.id
            group by v.lugarId
            """)
    List<MediaPuntuacion> medias();

    @Query("""
            select new app.serpau.lugares.repositorio.MediaPuntuacion(v.lugarId, avg(r.puntuacion))
            from Resena r, Visita v
            where r.visitaId = v.id and v.lugarId = :lugarId
            group by v.lugarId
            """)
    List<MediaPuntuacion> medias(@Param("lugarId") UUID lugarId);
}
