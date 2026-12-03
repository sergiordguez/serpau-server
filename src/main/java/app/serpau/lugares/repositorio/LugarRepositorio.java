package app.serpau.lugares.repositorio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.serpau.lugares.dominio.Categoria;
import app.serpau.lugares.dominio.Lugar;

public interface LugarRepositorio extends JpaRepository<Lugar, UUID> {

    List<Lugar> findByCategoria(Categoria categoria);

    // SQL nativo para no acoplar este módulo a la entidad Deseo
    @Query(value = """
            select distinct cast(lugar_id as text)
            from serpau.deseo
            where lugar_id is not null and cumplido_en is null
            """, nativeQuery = true)
    List<String> idsConDeseoPendiente();

    @Query(value = """
            select exists (
                select 1 from serpau.deseo
                where lugar_id = :lugarId and cumplido_en is null
            )
            """, nativeQuery = true)
    boolean tieneDeseoPendiente(@Param("lugarId") UUID lugarId);
}
