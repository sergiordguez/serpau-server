package app.serpau.lugares.repositorio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import app.serpau.lugares.dominio.Categoria;
import app.serpau.lugares.dominio.Lugar;

public interface LugarRepositorio extends JpaRepository<Lugar, UUID> {

    List<Lugar> findByCategoria(Categoria categoria);
}
