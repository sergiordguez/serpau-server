package app.serpau.albumes.repositorio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import app.serpau.albumes.dominio.Album;

public interface AlbumRepositorio extends JpaRepository<Album, UUID> {

    @Query("select a from Album a order by a.fecha desc nulls last, a.creadoEn desc")
    List<Album> todosOrdenados();
}
