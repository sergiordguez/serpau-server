package app.serpau.lugares.repositorio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.serpau.lugares.dominio.Visita;

public interface VisitaRepositorio extends JpaRepository<Visita, UUID> {

    List<Visita> findByLugarIdOrderByFechaDescCreadoEnDesc(UUID lugarId);

    @Query("""
            select new app.serpau.lugares.repositorio.EstadisticaVisitas(v.lugarId, count(v), max(v.fecha))
            from Visita v
            group by v.lugarId
            """)
    List<EstadisticaVisitas> estadisticas();

    @Query("""
            select new app.serpau.lugares.repositorio.EstadisticaVisitas(v.lugarId, count(v), max(v.fecha))
            from Visita v
            where v.lugarId = :lugarId
            group by v.lugarId
            """)
    List<EstadisticaVisitas> estadisticas(@Param("lugarId") UUID lugarId);
}
