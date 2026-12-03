package app.serpau.deseos.repositorio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import app.serpau.deseos.dominio.Deseo;

public interface DeseoRepositorio extends JpaRepository<Deseo, UUID> {

    @Query("select d from Deseo d where d.cumplidoEn is null order by d.creadoEn desc")
    List<Deseo> pendientes();

    @Query("select d from Deseo d where d.cumplidoEn is not null order by d.cumplidoEn desc, d.creadoEn desc")
    List<Deseo> cumplidos();
}
